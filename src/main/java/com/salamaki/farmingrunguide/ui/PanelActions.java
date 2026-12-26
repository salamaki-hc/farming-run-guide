package com.salamaki.farmingrunguide.ui;

import com.salamaki.farmingrunguide.model.PatchType;
import com.salamaki.farmingrunguide.run.RunMode;

/** What the panel can ask the plugin to do. Called on the Swing thread. */
public interface PanelActions
{
	void setMode(RunMode mode);

	void setExcluded(String patchId, boolean excluded);

	void setAnchor(String patchId, boolean anchor);

	/** Makes every ready patch of this type an anchor, in this run and later ones. */
	void setAnchorType(PatchType type, boolean anchor);

	/** Ignored while a run is in progress. */
	void moveStop(String stopId, boolean up);

	/** Moves a patch within its stop. Ignored while a run is in progress. */
	void movePatch(String patchId, boolean up);

	/** Back to the default stop and patch order. Ignored while a run is in progress. */
	void resetOrder();

	void setSeedChoice(PatchType type, boolean protectedGroup, int itemId);

	void captureKit();

	void startRun();

	void endRun();

	void skipPatch();

	void skipStop();
}
