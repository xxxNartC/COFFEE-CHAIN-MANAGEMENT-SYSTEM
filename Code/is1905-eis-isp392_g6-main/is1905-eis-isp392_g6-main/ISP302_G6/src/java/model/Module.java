package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Model cho Module (nhóm permission)
 */
public class Module {
    private Integer moduleID;
    private String moduleName;
    private String description;
    private String icon;
    private String status;

    // Permissions under this module
    private List<Permission> permissions = new ArrayList<>();

    public Module() {}

    public Module(Integer moduleID, String moduleName, String description, String icon, String status) {
        this.moduleID = moduleID;
        this.moduleName = moduleName;
        this.description = description;
        this.icon = icon;
        this.status = status;
    }

    public Integer getModuleID() {
        return moduleID;
    }

    public void setModuleID(Integer moduleID) {
        this.moduleID = moduleID;
    }

    public String getModuleName() {
        return moduleName;
    }

    public void setModuleName(String moduleName) {
        this.moduleName = moduleName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<Permission> getPermissions() {
        return permissions;
    }

    public void setPermissions(List<Permission> permissions) {
        this.permissions = permissions;
    }

    public void addPermission(Permission p) {
        if (p != null) this.permissions.add(p);
    }
}
