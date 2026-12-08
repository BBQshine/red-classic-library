package com.example.redclassic.vo;

/**
 * 可借副本下拉项。
 *
 * @param copyId 副本 ID
 * @param label  展示文本，例如“红岩 / BC1002 / 三楼A区-01-01”
 */
public record CopyOption(Long copyId, String label) {
}
