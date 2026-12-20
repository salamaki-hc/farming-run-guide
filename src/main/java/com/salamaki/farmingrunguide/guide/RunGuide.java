package com.salamaki.farmingrunguide.guide;

import java.util.Set;
import javax.inject.Singleton;
import lombok.Getter;
import lombok.Setter;
import net.runelite.api.GameObject;

/** What the overlays draw, set by the plugin on the client thread. Null progress means no run. */
@Singleton
public class RunGuide
{
	@Getter
	@Setter
	private volatile RunProgress progress;
	@Getter
	@Setter
	private volatile boolean atStop;
	@Getter
	@Setter
	private volatile Set<Integer> highlightItems = Set.of();
	@Getter
	@Setter
	private volatile GameObject patchObject;
	/** The progress box text: title then lines. */
	@Getter
	@Setter
	private volatile String[] lines = new String[0];
}
