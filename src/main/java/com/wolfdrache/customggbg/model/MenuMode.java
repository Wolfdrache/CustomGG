package com.wolfdrache.customggbg.model;

public enum MenuMode {
    All(true, true, true),
    OwnEdit(true, false, true),
    OwnAdd(true, true, false),
    AddEdit(false, true, true),
    Own(true, false, false),
    Add(false, true, false),
    Edit(false, false, true),
    Non(false, false, false);
    
    MenuMode(boolean ownPermission, boolean addPermission, boolean editPermission){
        this.ownPermission = ownPermission;
        this.addPermission = addPermission;
        this.editPermission = editPermission;
    }

    public final boolean ownPermission;
    public final boolean addPermission;
    public final boolean editPermission;
}
