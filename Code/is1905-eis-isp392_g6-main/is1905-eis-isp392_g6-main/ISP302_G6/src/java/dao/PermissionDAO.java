package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Module;
import model.Permission;
import service.JDBCUtils;

/**
 * DAO cho Permission và RolePermission
 */
public class PermissionDAO {

    public List<Permission> getAllPermissions() {
        List<Permission> list = new ArrayList<>();
        String sql = "SELECT p.permissionid, p.permissionname, p.permission_path AS permissionpath, p.description "
                   + "FROM \"Permission\" p ORDER BY p.permissionid";

        try (Connection conn = JDBCUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSetToPermission(rs));
            }
        } catch (SQLException e) {
            System.err.println("Lỗi getAllPermissions: " + e.getMessage());
        }
        return list;
    }

    public Permission findById(int id) {
        String sql = "SELECT p.permissionid, p.permissionname, p.permission_path AS permissionpath, p.description "
                   + "FROM \"Permission\" p WHERE p.permissionid = ?";

        try (Connection conn = JDBCUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSetToPermission(rs);
            }
        } catch (SQLException e) {
            System.err.println("Lỗi findById Permission: " + e.getMessage());
        }
        return null;
    }

    public Permission findByName(String name) {
        String sql = "SELECT p.permissionid, p.permissionname, p.permission_path AS permissionpath, p.description "
                   + "FROM \"Permission\" p WHERE p.permissionname = ?";

        try (Connection conn = JDBCUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSetToPermission(rs);
            }
        } catch (SQLException e) {
            System.err.println("Lỗi findByName Permission: " + e.getMessage());
        }
        return null;
    }

    public List<Permission> getPermissionsByRoleSettingId(int roleSettingId) {
        List<Permission> list = new ArrayList<>();
        String sql = "SELECT p.permissionid, p.permissionname, p.permission_path AS permissionpath, p.description "
                   + "FROM \"Permission\" p "
                   + "JOIN \"RolePermission\" rp ON rp.permissionid = p.permissionid "
                   + "WHERE rp.rolesettingid = ? ORDER BY p.permissionid";

        try (Connection conn = JDBCUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roleSettingId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToPermission(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi getPermissionsByRoleSettingId: " + e.getMessage());
        }
        return list;
    }

    public List<Permission> getPermissionsByRoleName(String roleName) {
        List<Permission> list = new ArrayList<>();
        String sql = "SELECT p.permissionid, p.permissionname, p.permission_path AS permissionpath, p.description "
                   + "FROM \"Permission\" p "
                   + "JOIN \"RolePermission\" rp ON rp.permissionid = p.permissionid "
                   + "JOIN \"Setting\" s ON s.settingid = rp.rolesettingid "
                   + "WHERE s.settingvalue = ? ORDER BY p.permissionid";

        try (Connection conn = JDBCUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, roleName);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToPermission(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi getPermissionsByRoleName: " + e.getMessage());
        }
        return list;
    }

    /**
     * Lấy toàn bộ quyền của 1 user theo userId bằng cách lấy RoleSettingID của user
     * và join qua bảng rolepermission -> permission.
     *
     * @param userId ID người dùng (integer)
     * @return List<Permission> (rỗng nếu không có quyền)
     */
    public List<Permission> getPermissionsByUserId(int userId) {
        List<Permission> list = new ArrayList<>();
        String sql = "SELECT p.permissionid, p.permissionname, p.permissionpath AS permissionpath, p.description "
                   + "FROM \"Permission\" p "
                   + "JOIN \"RolePermission\" rp ON rp.permissionid = p.permissionid "
                   + "JOIN \"User\" u ON u.rolesettingid = rp.rolesettingid "
                   + "WHERE u.userid = ? ORDER BY p.permissionid";

        try (Connection conn = JDBCUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToPermission(rs));
                }
            }

        } catch (SQLException e) {
            System.err.println("Lỗi getPermissionsByUserId: " + e.getMessage());
        }

        return list;
    }

    /**
     * Trả về danh sách Module, mỗi Module chứa list Permission ứng với roleSettingId
     */
    public List<Module> getModulesWithPermissionsByRoleSettingId(int roleSettingId) {
        List<Module> modules = new ArrayList<>();
        String sql = "SELECT m.moduleid, m.modulename, m.description AS moduledesc, m.icon, "
                   + "p.permissionid, p.permissionname, p.permissionpath, p.description AS permissiondesc "
                   + "FROM \"Module\" m "
                   + "JOIN \"Permission\" p ON p.moduleid = m.moduleid "
                   + "JOIN \"RolePermission\" rp ON rp.permissionid = p.permissionid "
                   + "WHERE rp.rolesettingid = ? AND m.status = 'Active' AND p.status = 'Active' "
                   + "ORDER BY m.moduleid, p.permissionid";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roleSettingId);
            try (ResultSet rs = ps.executeQuery()) {
                Module currentModule = null;
                Integer lastModuleId = null;
                while (rs.next()) {
                    Integer mid = rs.getInt("moduleid");
                    if (lastModuleId == null || !lastModuleId.equals(mid)) {
                        currentModule = new Module();
                        currentModule.setModuleID(mid);
                        currentModule.setModuleName(rs.getString("modulename"));
                        currentModule.setDescription(rs.getString("moduledesc"));
                        currentModule.setIcon(rs.getString("icon"));
                        modules.add(currentModule);
                        lastModuleId = mid;
                    }

                    Permission p = new Permission();
                    p.setPermissionID(rs.getInt("permissionid"));
                    p.setPermissionName(rs.getString("permissionname"));
                    p.setPermissionPath(rs.getString("permissionpath"));
                    p.setDescription(rs.getString("permissiondesc"));
                    p.setModuleID(mid);
                    p.setModuleName(rs.getString("modulename"));
                    p.setModuleIcon(rs.getString("icon"));

                    if (currentModule != null) currentModule.addPermission(p);
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi getModulesWithPermissionsByRoleSettingId: " + e.getMessage());
        }

        return modules;
    }

    /**
     * Trả về danh sách Module, mỗi Module chứa list Permission ứng với userId
     */
    public List<Module> getModulesWithPermissionsByUserId(int userId) {
        List<Module> modules = new ArrayList<>();
        String sql = "SELECT m.moduleid, m.modulename, m.description AS moduledesc, m.icon, "
                   + "p.permissionid, p.permissionname, p.permissionpath, p.description AS permissiondesc "
                   + "FROM \"Module\" m "
                   + "JOIN \"Permission\" p ON p.moduleid = m.moduleid "
                   + "JOIN \"RolePermission\" rp ON rp.permissionid = p.permissionid "
                   + "JOIN \"User\" u ON u.rolesettingid = rp.rolesettingid "
                   + "WHERE u.userid = ? AND m.status = 'Active' AND p.status = 'Active' "
                   + "ORDER BY m.moduleid, p.permissionid";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                Module currentModule = null;
                Integer lastModuleId = null;
                while (rs.next()) {
                    Integer mid = rs.getInt("moduleid");
                    if (lastModuleId == null || !lastModuleId.equals(mid)) {
                        currentModule = new Module();
                        currentModule.setModuleID(mid);
                        currentModule.setModuleName(rs.getString("modulename"));
                        currentModule.setDescription(rs.getString("moduledesc"));
                        currentModule.setIcon(rs.getString("icon"));
                        modules.add(currentModule);
                        lastModuleId = mid;
                    }

                    Permission p = new Permission();
                    p.setPermissionID(rs.getInt("permissionid"));
                    p.setPermissionName(rs.getString("permissionname"));
                    p.setPermissionPath(rs.getString("permissionpath"));
                    p.setDescription(rs.getString("permissiondesc"));
                    p.setModuleID(mid);
                    p.setModuleName(rs.getString("modulename"));
                    p.setModuleIcon(rs.getString("icon"));

                    if (currentModule != null) currentModule.addPermission(p);
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi getModulesWithPermissionsByUserId: " + e.getMessage());
        }

        return modules;
    }

    public boolean assignPermissionToRole(int roleSettingId, int permissionId) {
        String sql = "INSERT INTO \"RolePermission\" (rolesettingid, permissionid) VALUES (?, ?) ON CONFLICT DO NOTHING";
        try (Connection conn = JDBCUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roleSettingId);
            ps.setInt(2, permissionId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Lỗi assignPermissionToRole: " + e.getMessage());
            return false;
        }
    }

    public boolean removePermissionFromRole(int roleSettingId, int permissionId) {
        String sql = "DELETE FROM \"RolePermission\" WHERE rolesettingid = ? AND permissionid = ?";
        try (Connection conn = JDBCUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roleSettingId);
            ps.setInt(2, permissionId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Lỗi removePermissionFromRole: " + e.getMessage());
            return false;
        }
    }

    private Permission mapResultSetToPermission(ResultSet rs) throws SQLException {
        Permission p = new Permission();
        p.setPermissionID(rs.getInt("permissionid"));
        p.setPermissionName(rs.getString("permissionname"));
        // alias là permissionpath
        p.setPermissionPath(rs.getString("permissionpath"));
        p.setDescription(rs.getString("description"));
        return p;
    }
}
