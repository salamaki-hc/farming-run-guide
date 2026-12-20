package com.salamaki.farmingrunguide.state;

/** Reads one value of the logged-in profile's RuneLite config. Wraps ConfigManager.getRSProfileConfiguration. */
@FunctionalInterface
public interface ConfigSource
{
	String get(String group, String key);
}
