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
package com.sevtinge.hyperceiler.prefs;

import static com.sevtinge.hyperceiler.BuildConfig.APPLICATION_ID;
import static com.sevtinge.hyperceiler.utils.SQLiteDatabaseHelper.isDatabaseLocked;
import static com.sevtinge.hyperceiler.utils.SQLiteDatabaseHelper.queryList;
import static com.sevtinge.hyperceiler.utils.devicesdk.SystemSDKKt.getCurrentUserId;
import static com.sevtinge.hyperceiler.utils.devicesdk.SystemSDKKt.getWhoAmI;
import static com.sevtinge.hyperceiler.utils.shell.ShellUtils.rootExecCmd;

import android.annotation.SuppressLint;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.AttributeSet;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.sevtinge.hyperceiler.R;
import com.sevtinge.hyperceiler.utils.PackagesUtils;
import com.sevtinge.hyperceiler.utils.log.AndroidLogUtils;

import java.util.ArrayList;
import java.util.List;

public class PreferenceHeader extends XmlPreference {

    public static ArrayList<String> mUninstallApp = new ArrayList<>();
    public static ArrayList<String> mDisableOrHiddenApp = new ArrayList<>();
    public static ArrayList<String> mNoScoped = new ArrayList<>();

    public static List<String> scope = new ArrayList<String>();
    public static List<String> notInSelectedScope = new ArrayList<String>();

    private static boolean isScopeGet = false;
    private static boolean isScopeGetFailed = false;

    public PreferenceHeader(@NonNull Context context) {
        super(context);
        init(context);
    }

    public PreferenceHeader(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public PreferenceHeader(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }


    private void init(Context context) {
        setLayoutResource(R.layout.preference_header);
        if (!isScopeGet && !isScopeGetFailed) if (getWhoAmI().equals("root")) getScope();
        if (isUninstall(context)) {
            String entry = " - " + getTitle() + " (" + getSummary() + ")";
            if (!mUninstallApp.contains(entry)) mUninstallApp.add(entry);
            setVisible(false);
        } else if (isDisable(context) || isHidden(context)) {
            String entry = " - " + getTitle() + " (" + getSummary() + ")";
            if (!mDisableOrHiddenApp.contains(entry)) mDisableOrHiddenApp.add(entry);
            setVisible(false);
        }
        if (!scope.contains(getSummary()) && (getSummary() != null) && isScopeGet && !isScopeGetFailed) {
            String pkg = (String) getSummary();
            if (!notInSelectedScope.contains(pkg)) notInSelectedScope.add(pkg);
            String string = " - " + getTitle() + " (" + pkg + ")";
            if (!mDisableOrHiddenApp.contains(string) && !mUninstallApp.contains(string) && !mNoScoped.contains(string)) mNoScoped.add(string);
            setVisible(false);
        }
    }

    private boolean isUninstall(Context context) {
        if (getSummary() == null || "android".contentEquals(getSummary())) return false;
        return PackagesUtils.isUninstall(context, (String) getSummary());
    }

    private boolean isDisable(Context context) {
        if (getSummary() == null || "android".contentEquals(getSummary())) return false;
        return PackagesUtils.isDisable(context, (String) getSummary());
    }

    private boolean isHidden(Context context) {
        if (getSummary() == null || "android".contentEquals(getSummary())) return false;
        return PackagesUtils.isHidden(context, (String) getSummary());
    }

    @SuppressLint("Range")
    private void getScope() {
        int userId = getCurrentUserId();
        SQLiteDatabase db = null;
        Cursor cursor = null;

        try {
            rootExecCmd("mkdir -p /data/local/tmp/HyperCeiler/cache/ && cp -r /data/adb/lspd/config /data/local/tmp/HyperCeiler/cache/ && chmod -R 777 /data/local/tmp/HyperCeiler/cache/config");

            String dbPath = "/data/local/tmp/HyperCeiler/cache/config/modules_config.db";
            db = SQLiteDatabase.openDatabase(dbPath, null, SQLiteDatabase.OPEN_READWRITE);

            if (isDatabaseLocked(db)) {
                AndroidLogUtils.logW("PreferenceHeader", "Database locked, skip get scope.");
                isScopeGetFailed = true;
                return;
            }

            String tableName = "modules";
            String[] columns = {"mid"};
            String selection = "module_pkg_name = ?";
            String[] selectionArgs = {APPLICATION_ID};

            cursor = db.query(tableName, columns, selection, selectionArgs, null, null, null);

            if (cursor != null && cursor.moveToFirst()) {
                java.util.Set<String> candidates = new java.util.LinkedHashSet<>();

                do {
                    String mid = cursor.getString(cursor.getColumnIndex("mid"));
                    if (mid != null) {
                        try {
                            candidates.addAll(queryList(db, "app_pkg_name", "scope", "mid = ?", new String[]{mid}, true));
                        } catch (Throwable t) {
                            AndroidLogUtils.logW("PreferenceHeader", "Failed querying scope by mid=" + mid, t);
                        }
                    }
                    try {
                        List<String> scopeUid = queryList(db, "app_pkg_name", "scope", "user_id = ?", new String[]{String.valueOf(userId)}, true);
                        candidates.retainAll(scopeUid);
                    } catch (Throwable t) {
                        AndroidLogUtils.logW("PreferenceHeader", "Failed querying scope by user_id=" + userId, t);
                    }
                } while (cursor.moveToNext());

                scope = new ArrayList<>(candidates);
            }

        } catch (Exception e) {
            isScopeGetFailed = true;
            AndroidLogUtils.logW("PreferenceHeader", "Database error: ", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }

        isScopeGet = true;
    }

}