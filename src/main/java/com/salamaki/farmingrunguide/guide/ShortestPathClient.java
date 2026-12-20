package com.salamaki.farmingrunguide.guide;

import java.util.Map;
import java.util.Objects;
import javax.inject.Inject;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.events.PluginMessage;

/** Drives the Shortest Path plugin through its plugin messages. */
public class ShortestPathClient
{
	private static final String NAMESPACE = "shortestpath";

	private final EventBus eventBus;
	private WorldPoint lastTarget;

	@Inject
	public ShortestPathClient(EventBus eventBus)
	{
		this.eventBus = eventBus;
	}

	/** Sends a new target only when it changed. */
	public void pathTo(WorldPoint target)
	{
		if (Objects.equals(target, lastTarget))
		{
			return;
		}
		lastTarget = target;
		eventBus.post(new PluginMessage(NAMESPACE, "path", Map.of("target", target)));
	}

	public void clear()
	{
		lastTarget = null;
		eventBus.post(new PluginMessage(NAMESPACE, "clear", Map.of()));
	}
}
