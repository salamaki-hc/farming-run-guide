package com.salamaki.farmingrunguide.ui;

import com.salamaki.farmingrunguide.model.PatchType;
import com.salamaki.farmingrunguide.run.RunMode;
import java.util.List;
import lombok.Value;

/** Everything the panel shows, worked out on the client thread with item names resolved. */
@Value
public class PanelView
{
	List<String> notices;
	RunMode mode;
	String summary;
	boolean bankOpen;
	boolean runActive;
	String runProgress;
	List<StopRow> stops;
	List<PatchRow> excluded;
	/** Ready patches that can be anchors; filled in anchor mode. */
	List<PatchRow> anchorCandidates;
	List<String> notSeen;
	/** Patches left out because they are still growing, soonest first. */
	List<String> growing;
	List<String> items;
	List<String> warnings;
	List<String> missingFromInventory;
	List<SeedChoiceRow> seedChoices;
	String kitSummary;

	@Value
	public static class StopRow
	{
		String stopId;
		String title;
		String arrival;
		List<PatchRow> patches;
	}

	@Value
	public static class PatchRow
	{
		String patchId;
		String text;
		boolean anchor;
		boolean addOn;
	}

	@Value
	public static class SeedOption
	{
		int itemId;
		String name;

		@Override
		public String toString()
		{
			return name;
		}
	}

	@Value
	public static class SeedChoiceRow
	{
		PatchType type;
		String label;
		boolean protectedGroup;
		List<SeedOption> options;
		int selected;
	}

	public static PanelView message(String notice)
	{
		return new PanelView(List.of(notice), RunMode.EVERYTHING_READY, "", false, false, "", List.of(), List.of(), List.of(),
			List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), "");
	}
}
