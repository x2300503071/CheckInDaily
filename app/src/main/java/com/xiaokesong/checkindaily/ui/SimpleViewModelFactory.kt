package com.xiaokesong.checkindaily.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

/**
 * <summary>
 * 用 lambda 创建 ViewModel 的简易工厂。
 * </summary>
 */
class SimpleViewModelFactory<T : ViewModel>(
    private val create: () -> T, // 创建函数
) : ViewModelProvider.Factory {
    /**
     * <summary>
     * 按类型创建 ViewModel。
     * </summary>
     */
    @Suppress("UNCHECKED_CAST")
    override fun <VM : ViewModel> create(modelClass: Class<VM>): VM = create() as VM
}
