package com.salamaki.farmingrunguide;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class FarmingRunGuidePluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(FarmingRunGuidePlugin.class);
		RuneLite.main(args);
	}
}
