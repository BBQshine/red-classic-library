package com.example.redclassic.vo;

/**
 * 权限矩阵的一行。
 */
public record PermissionItem(String module, String superAdmin, String librarian, String student) {
}
