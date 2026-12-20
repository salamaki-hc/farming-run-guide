package com.salamaki.farmingrunguide.ui;

import com.salamaki.farmingrunguide.model.PatchType;
import com.salamaki.farmingrunguide.run.RunMode;

/** What the panel can ask the plugin to do. Called on the Swing thread. */
public interface PanelActions
{
	void setMode(RunMode mode);

	void setExcluded(String patchId, boolean excluded);

	void setAnchor(String patchId, boolean anchor);

	void moveStop(String stopId, boolean up);

	void setSeedChoice(PatchType type, boolean protectedGroup, int itemId);

	void captureKit();

	void startRun();

	void endRun();

	void skipPatch();

	void skipStop();
}
