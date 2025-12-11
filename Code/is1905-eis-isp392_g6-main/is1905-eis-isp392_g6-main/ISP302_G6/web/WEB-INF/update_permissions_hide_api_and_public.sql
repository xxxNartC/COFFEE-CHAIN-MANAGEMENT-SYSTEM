-- update_permissions_hide_api_and_public.sql
-- Purpose: hide API endpoints and public auth UI entries from menus by
-- setting RolePermission.CanView = FALSE (and disabling add/edit/delete)
-- and marking Permission.Status = 'Hidden' so the frontend can easily filter them.

-- Run this against the same database/schema used by the application.
-- Example (psql): psql -h <host> -U <user> -d <db> -f update_permissions_hide_api_and_public.sql


BEGIN;

-- 1) Hide all API permissions (by permissionname prefix or permissionpath starting with /api)
UPDATE rolepermission
SET canview = FALSE, canadd = FALSE, canedit = FALSE, candelete = FALSE
WHERE permissionid IN (
    SELECT permissionid FROM permission
    WHERE permissionname LIKE 'API_%' OR permissionpath LIKE '/api/%'
);

-- 2) Hide public authentication endpoints (these are normally not shown in the main UI menus)
UPDATE rolepermission
SET canview = FALSE, canadd = FALSE, canedit = FALSE, candelete = FALSE
WHERE permissionid IN (
    SELECT permissionid FROM permission
    WHERE permissionpath IN (
        '/auth/login',
        '/auth/logout',
        '/auth/google',
        '/auth/forgot-password',
        '/auth/forgot-password/otp',
        '/auth/forgot-password/reset',
        '/auth/forgot-password/resend'
    )
);

-- 3) Optionally hide other non-UI or placeholder routes (examples from the seed file)
--    Add or remove paths in the IN(...) list below to match your app's routes you want hidden.
UPDATE rolepermission
SET canview = FALSE, canadd = FALSE, canedit = FALSE, candelete = FALSE
WHERE permissionid IN (
    SELECT permissionid FROM permission
    WHERE permissionpath IN (
        '/api/products',
        '/api/orders'
    )
);

-- 4) Mark the corresponding permission rows as Hidden so UI can filter on permission.status
UPDATE permission
SET status = 'Hidden'
WHERE permissionname LIKE 'API_%'
   OR permissionpath LIKE '/api/%'
   OR permissionpath IN (
        '/auth/login',
        '/auth/logout',
        '/auth/google',
        '/auth/forgot-password',
        '/auth/forgot-password/otp',
        '/auth/forgot-password/reset',
        '/auth/forgot-password/resend',
        '/api/products',
        '/api/orders'
   );

-- 5) (Optional) If you want to ensure there is an explicit RolePermission row for every role
--    and these permissions (so UI logic that expects RolePermission rows works), you can
--    insert missing rows with CanView = FALSE. Uncomment and tailor the block below if needed.
--
-- INSERT INTO "RolePermission" ("RoleSettingID","PermissionID","CanView","CanAdd","CanEdit","CanDelete")
-- SELECT s."SettingID", p."PermissionID", FALSE, FALSE, FALSE, FALSE
-- FROM "Setting" s CROSS JOIN "Permission" p
-- WHERE p."PermissionName" LIKE 'API_%' OR p."PermissionPath" LIKE '/api/%'
--   AND NOT EXISTS (
--       SELECT 1 FROM "RolePermission" rp WHERE rp."RoleSettingID" = s."SettingID" AND rp."PermissionID" = p."PermissionID"
--   );

COMMIT;

-- End of update_permissions_hide_api_and_public.sql
