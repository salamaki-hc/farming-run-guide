package com.salamaki.farmingrunguide.guide;

import java.util.ArrayList;
import java.util.List;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.PluginMessage;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class ShortestPathClientTest
{
	public static class Listener
	{
		final List<PluginMessage> seen = new ArrayList<>();

		@Subscribe
		public void onPluginMessage(PluginMessage m)
		{
			seen.add(m);
		}
	}

	@Test
	public void postsPathAndClear()
	{
		EventBus bus = new EventBus();
		Listener listener = new Listener();
		bus.register(listener);
		ShortestPathClient client = new ShortestPathClient(bus);
		WorldPoint target = new WorldPoint(3605, 3529, 0);

		client.pathTo(target);
		client.clear();

		assertEquals(2, listener.seen.size());
		assertEquals("shortestpath", listener.seen.get(0).getNamespace());
		assertEquals("path", listener.seen.get(0).getName());
		assertEquals(target, listener.seen.get(0).getData().get("target"));
		assertEquals("shortestpath", listener.seen.get(1).getNamespace());
		assertEquals("clear", listener.seen.get(1).getName());
	}

	@Test
	public void sameTargetIsSentOnce()
	{
		EventBus bus = new EventBus();
		Listener listener = new Listener();
		bus.register(listener);
		ShortestPathClient client = new ShortestPathClient(bus);

		client.pathTo(new WorldPoint(1, 2, 0));
		client.pathTo(new WorldPoint(1, 2, 0));
		client.clear();
		client.pathTo(new WorldPoint(1, 2, 0));

		assertEquals(3, listener.seen.size());
	}
}
