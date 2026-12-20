package com.salamaki.farmingrunguide.state;

/** Reads and writes the logged-in profile's RuneLite config. Wraps ConfigManager's RS profile methods. */
public interface ProfileConfig extends ConfigSource
{
	void set(String group, String key, String value);
}
