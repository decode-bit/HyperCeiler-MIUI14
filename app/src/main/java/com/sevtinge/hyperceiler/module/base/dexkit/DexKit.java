/*
 * This file is part of HyperCeiler.

 * HyperCeiler is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as
 * published by the Free Software Foundation, either version 3 of the
 * License.

 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.

 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.

 * Copyright (C) 2023-2025 HyperCeiler Contributions
 */
package com.sevtinge.hyperceiler.module.base.dexkit;

import static com.sevtinge.hyperceiler.module.base.tool.AppsTool.getPackageVersionCode;
import static com.sevtinge.hyperceiler.module.base.tool.AppsTool.getPackageVersionName;
import static com.sevtinge.hyperceiler.utils.devicesdk.SystemSDKKt.getSystemVersionIncremental;
import static com.sevtinge.hyperceiler.utils.shell.ShellUtils.rootExecCmd;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.sevtinge.hyperceiler.R;
import com.sevtinge.hyperceiler.utils.log.XposedLogUtils;
import com.tencent.mmkv.MMKV;

import org.jetbrains.annotations.NotNull;
import org.luckypray.dexkit.DexKitBridge;
import org.luckypray.dexkit.result.BaseDataList;
import org.luckypray.dexkit.result.ClassData;
import org.luckypray.dexkit.result.ClassDataList;
import org.luckypray.dexkit.result.FieldData;
import org.luckypray.dexkit.result.FieldDataList;
import org.luckypray.dexkit.result.MethodData;
import org.luckypray.dexkit.result.MethodDataList;
import org.luckypray.dexkit.result.base.BaseData;
import org.luckypray.dexkit.wrap.DexClass;
import org.luckypray.dexkit.wrap.DexField;
import org.luckypray.dexkit.wrap.DexMethod;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import de.robv.android.xposed.callbacks.XC_LoadPackage;

/**
 * @author 焕晨HChen
 * @co-author Ling Qiqi
 */
public class DexKit {
    private static String TAG = "DexKit";
    private static volatile boolean isInit = false;
    private static final int mVersion = 6;
    private static final String MMKV_PATH = "/files/hyperceiler/mmkv";
    private static XC_LoadPackage.LoadPackageParam mParam;
    private static final String TYPE_METHOD = "METHOD";
    private static final String TYPE_CLASS = "CLASS";
    private static final String TYPE_FIELD = "FIELD";

    private static volatile MMKV mMMKV = null;
    private static volatile Gson mGson = null;
    private static volatile DexKitBridge mDexKitBridge = null;

    public static void ready(XC_LoadPackage.LoadPackageParam param, String tag) {
        mParam = param;
        TAG = tag;
        isInit = false;
    }

    @NotNull
    public static synchronized DexKitBridge initDexkitBridge() {
        if (mDexKitBridge != null)
            return mDexKitBridge;
        if (isInit)
            throw new RuntimeException(TAG + ": mDexKitBridge is null!");
        if (mParam == null)
            throw new RuntimeException(TAG + ": lpparam is null!");

        String hostDir = mParam.appInfo.sourceDir,
                mmkvPath = mParam.appInfo.dataDir + MMKV_PATH;
        mGson = new GsonBuilder().disableHtmlEscaping().setPrettyPrinting().create();

        // 启动 MMKV（使用统一 String 读写与包名前缀键，避免 int/String 类型冲突导致缓存反复清空）
        try {
            MMKV.initialize(mmkvPath, System::loadLibrary);
            mMMKV = MMKV.mmkvWithID("dexkit_cache", MMKV.MULTI_PROCESS_MODE);

            String osVersion = getSystemVersionIncremental();
            String pkgVersionName = getPackageVersionName(mParam);
            int pkgVersionCode = getPackageVersionCode(mParam);

            boolean needClear = false;
            boolean hasPkgVersion = !Objects.equals(pkgVersionName, "null") && pkgVersionCode != -1;
            String pkgVersion = hasPkgVersion ? pkgVersionName + "(" + pkgVersionCode + ")" : null;

            String versionKey = mParam.packageName + "_version";
            String pkgVersionKey = mParam.packageName + "_pkgVersion";

            if (mMMKV.containsKey(versionKey)) {
                int version = 0;
                try {
                    String raw = mMMKV.getString(versionKey, "0");
                    version = raw == null ? 0 : Integer.parseInt(raw.trim());
                } catch (Throwable ignore) {
                    needClear = true;
                }
                if (version != mVersion) {
                    XposedLogUtils.logD(TAG, "DexKit version changed, clear cache: " + version + " -> " + mVersion);
                    needClear = true;
                }
            } else if (mMMKV.containsKey("version")) {
                needClear = true;
            }

            if (hasPkgVersion) {
                if (mMMKV.containsKey(pkgVersionKey)) {
                    String oldPkgVersion = mMMKV.getString(pkgVersionKey, "null");
                    if (!Objects.equals(pkgVersion, oldPkgVersion)) {
                        XposedLogUtils.logD(TAG, "Package version changed, clear cache: " + oldPkgVersion + " -> " + pkgVersion);
                        needClear = true;
                    }
                } else {
                    needClear = true;
                }
            }

            // 对于长时间恒定不变的应用版本号但内部有改动的简易处理方式（如 com.android.systemui）
            if ("com.android.systemui".equals(mParam.packageName)) {
                String osKey = mParam.packageName + "_osVersion";
                if (mMMKV.containsKey(osKey)) {
                    String oldOSVersion = mMMKV.getString(osKey, "null");
                    if (!Objects.equals(osVersion, oldOSVersion)) {
                        XposedLogUtils.logD(TAG, "OS version changed for SystemUI, clear cache: " + oldOSVersion + " -> " + osVersion);
                        needClear = true;
                    }
                } else {
                    needClear = true;
                }
            }

            if (needClear) {
                mMMKV.clearAll();
                needClear = false;
            }

            mMMKV.putString(versionKey, String.valueOf(mVersion));
            if (hasPkgVersion) {
                mMMKV.putString(pkgVersionKey, pkgVersion);
            }
            if ("com.android.systemui".equals(mParam.packageName)) {
                mMMKV.putString(mParam.packageName + "_osVersion", osVersion);
            }
        } catch (Throwable t) {
            XposedLogUtils.logW(TAG, "Failed to init MMKV dexkit cache: " + t.getMessage(), t);
            mMMKV = null;
        }

        // 启动 DexKit
        System.loadLibrary("dexkit");
        mDexKitBridge = DexKitBridge.create(hostDir);
        isInit = true;

        return mDexKitBridge;
    }

    /**
     * 虽然泛型对 kt 不慎友好，但是已经是最好的方法了。
     */
    public static <T> T findMember(@NonNull String key, IDexKit iDexKit) {
        return findMember(key, mParam.classLoader, iDexKit);
    }

    public static <T> T findMember(@NonNull String key, ClassLoader classLoader, IDexKit iDexKit) {
        DexKitBridge dexKitBridge = initDexkitBridge();
        String descriptor = mMMKV == null ? "" : mMMKV.getString(key, "");
        if (descriptor == null || descriptor.isEmpty()) {
            try {
                BaseData baseData = iDexKit.dexkit(dexKitBridge);
                if (baseData instanceof FieldData fieldData) {
                    safePutMember(key, new MemberData(TYPE_FIELD, fieldData.toDexField().serialize()));
                    return (T) fieldData.getFieldInstance(classLoader);
                } else if (baseData instanceof MethodData methodData) {
                    safePutMember(key, new MemberData(TYPE_METHOD, methodData.toDexMethod().serialize()));
                    return (T) methodData.getMethodInstance(classLoader);
                } else if (baseData instanceof ClassData classData) {
                    safePutMember(key, new MemberData(TYPE_CLASS, classData.toDexType().serialize()));
                    return (T) classData.getInstance(classLoader);
                }
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
        } else {
            try {
                MemberData data = mGson.fromJson(descriptor, new TypeToken<MemberData>() {
                }.getType());
                if (data != null && data.type != null) {
                    switch (data.type) {
                        case TYPE_METHOD -> {
                            return (T) new DexMethod(data.serialize).getMethodInstance(classLoader);
                        }
                        case TYPE_FIELD -> {
                            return (T) new DexField(data.serialize).getFieldInstance(classLoader);
                        }
                        case TYPE_CLASS -> {
                            return (T) new DexClass(data.serialize).getInstance(classLoader);
                        }
                    }
                }
            } catch (NoSuchMethodException | NoSuchFieldException | ClassNotFoundException e) {
                if (mMMKV != null) {
                    mMMKV.removeValueForKey(key);
                }
                throw new RuntimeException(e);
            } catch (Throwable t) {
                XposedLogUtils.logW(TAG, "Corrupted dexkit cache for key=" + key + ", clearing entry", t);
                if (mMMKV != null) {
                    mMMKV.removeValueForKey(key);
                }
                return findMember(key, classLoader, iDexKit);
            }
        }
        return null;
    }

    public static <T> List<T> findMemberList(@NonNull String key, IDexKitList iDexKitList) {
        return findMemberList(key, mParam.classLoader, iDexKitList);
    }

    public static <T> List<T> findMemberList(@NonNull String key, ClassLoader classLoader, IDexKitList iDexKitList) {
        DexKitBridge dexKitBridge = initDexkitBridge();
        String descriptor = mMMKV == null ? "" : mMMKV.getString(key, "");
        if (descriptor == null || descriptor.isEmpty()) {
            try {
                BaseDataList<?> baseDataList = iDexKitList.dexkit(dexKitBridge);
                ArrayList<String> serializeList = new ArrayList<>();
                ArrayList<T> instanceList = new ArrayList<>();
                if (baseDataList instanceof FieldDataList fieldDataList) {
                    for (FieldData f : fieldDataList) {
                        serializeList.add(f.toDexField().serialize());
                        instanceList.add((T) f.getFieldInstance(classLoader));
                    }
                    safePutMember(key, new MemberData(TYPE_FIELD, serializeList));
                    return instanceList;
                } else if (baseDataList instanceof MethodDataList methodDataList) {
                    for (MethodData m : methodDataList) {
                        serializeList.add(m.toDexMethod().serialize());
                        instanceList.add((T) m.getMethodInstance(classLoader));
                    }
                    safePutMember(key, new MemberData(TYPE_METHOD, serializeList));
                    return instanceList;
                } else if (baseDataList instanceof ClassDataList classDataList) {
                    for (ClassData c : classDataList) {
                        serializeList.add(c.toDexType().serialize());
                        instanceList.add((T) c.getInstance(classLoader));
                    }
                    safePutMember(key, new MemberData(TYPE_CLASS, serializeList));
                    return instanceList;
                }
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
        } else {
            try {
                MemberData data = mGson.fromJson(descriptor, new TypeToken<MemberData>() {
                }.getType());
                ArrayList<T> instanceList = new ArrayList<>();
                if (data != null && data.type != null && data.serializeList != null) {
                    switch (data.type) {
                        case TYPE_METHOD -> {
                            for (String s : data.serializeList) {
                                instanceList.add((T) new DexMethod(s).getMethodInstance(classLoader));
                            }
                            return instanceList;
                        }
                        case TYPE_FIELD -> {
                            for (String s : data.serializeList) {
                                instanceList.add((T) new DexField(s).getFieldInstance(classLoader));
                            }
                            return instanceList;
                        }
                        case TYPE_CLASS -> {
                            for (String s : data.serializeList) {
                                instanceList.add((T) new DexClass(s).getInstance(classLoader));
                            }
                            return instanceList;
                        }
                    }
                }
            } catch (NoSuchMethodException | NoSuchFieldException | ClassNotFoundException e) {
                if (mMMKV != null) {
                    mMMKV.removeValueForKey(key);
                }
                throw new RuntimeException(e);
            } catch (Throwable t) {
                XposedLogUtils.logW(TAG, "Corrupted dexkit list cache for key=" + key + ", clearing entry", t);
                if (mMMKV != null) {
                    mMMKV.removeValueForKey(key);
                }
                return findMemberList(key, classLoader, iDexKitList);
            }
        }
        return new ArrayList<>();
    }

    private static void safePutMember(@NonNull String key, @NonNull MemberData data) {
        if (mMMKV == null || mGson == null) return;
        try {
            mMMKV.putString(key, mGson.toJson(data) + "\n\n");
        } catch (Throwable t) {
            XposedLogUtils.logW(TAG, "Failed to write dexkit cache for key=" + key + ": " + t.getMessage(), t);
        }
    }

    public static void deleteAllCache(Context context) {
        String[] folderNames = context.getResources().getStringArray(R.array.xposed_scope);
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.submit(() -> {
            for (String folderName : folderNames) {
                try {
                    String folderPath = "/data/data/" + folderName + MMKV_PATH;
                    rootExecCmd("rm -rf " + folderPath);
                    folderPath = "/data/user_de/0/" + folderName + MMKV_PATH;
                    rootExecCmd("rm -rf " + folderPath);
                } catch (Throwable t) {
                    XposedLogUtils.logW(TAG, "Failed to delete cache for " + folderName + ": " + t.getMessage(), t);
                }
            }
        });
    }

    /**
     * 请勿手动调用。
     */
    public static synchronized void close() {
        if (!isInit) return;

        if (mDexKitBridge != null) {
            mDexKitBridge.close();
            mDexKitBridge = null;
        }
        if (mMMKV != null) {
            mMMKV.close();
            mMMKV = null;
        }
        mParam = null;
        mGson = null;
        isInit = false;
    }

    private static final class MemberData {
        public String type;
        public String serialize = "";

        public ArrayList<String> serializeList = new ArrayList<>();

        public MemberData(String type, String serialize) {
            this.type = type;
            this.serialize = serialize;
        }

        public MemberData(String type, ArrayList<String> serializeList) {
            this.type = type;
            this.serializeList = serializeList;
        }

        @NonNull
        @Override
        public String toString() {
            return "Type: " + type + ", Serialize: " + serialize + ", SerializeList: " + serializeList;
        }

        @Override
        public boolean equals(@Nullable Object obj) {
            return obj instanceof MemberData memberData
                    && Objects.equals(memberData.type, type)
                    && Objects.equals(memberData.serialize, serialize)
                    && Objects.equals(memberData.serializeList, serializeList);
        }
    }
}
