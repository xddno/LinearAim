package com.linearaim.core;

/**
 * 配置层使用的最小日志接口，由各加载器适配到自己的日志实现。
 */
public interface SettingsLog {
	void info(String message);

	void warn(String message, Throwable error);

	void error(String message, Throwable error);
}
