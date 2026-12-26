package com.salamaki.guidedfarmruns;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class GuidedFarmRunsPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(GuidedFarmRunsPlugin.class);
		RuneLite.main(args);
	}
}
