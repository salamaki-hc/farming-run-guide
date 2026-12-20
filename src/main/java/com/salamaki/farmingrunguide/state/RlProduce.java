/*
 * Ported from RuneLite's Time Tracking plugin (timetracking/farming).
 *
 * Copyright (c) 2018 Abex
 * Copyright (c) 2018, NotFoxtrot <https://github.com/NotFoxtrot>
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *     list of conditions and the following disclaimer.
 *  2. Redistributions in binary form must reproduce the above copyright notice,
 *     this list of conditions and the following disclaimer in the documentation
 *     and/or other materials provided with the distribution.
 *
 *  THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 *  ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 *  WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 *  DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR
 *  ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 *  (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 *  LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 *  ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 *  (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 *  SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package com.salamaki.farmingrunguide.state;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Growth timing per crop: minutes per stage, stages, and harvest regrowth. */
@RequiredArgsConstructor
@Getter
enum RlProduce
{
	WEEDS(5, 4, 0, 1),
	SCARECROW(5, 4, 0, 1),
	POTATO(10, 5, 0, 3),
	ONION(10, 5, 0, 3),
	CABBAGE(10, 5, 0, 3),
	TOMATO(10, 5, 0, 3),
	SWEETCORN(10, 7, 0, 3),
	STRAWBERRY(10, 7, 0, 3),
	WATERMELON(10, 9, 0, 3),
	SNAPE_GRASS(10, 8, 0, 3),
	MARIGOLD(5, 5, 0, 1),
	ROSEMARY(5, 5, 0, 1),
	NASTURTIUM(5, 5, 0, 1),
	WOAD(5, 5, 0, 1),
	LIMPWURT(5, 5, 0, 1),
	WHITE_LILY(5, 5, 0, 1),
	REDBERRIES(20, 6, 20, 5),
	CADAVABERRIES(20, 7, 20, 5),
	DWELLBERRIES(20, 8, 20, 5),
	JANGERBERRIES(20, 9, 20, 5),
	WHITEBERRIES(20, 9, 20, 5),
	POISON_IVY(20, 9, 20, 5),
	BARLEY(10, 5, 0, 3),
	HAMMERSTONE(10, 5, 0, 3),
	ASGARNIAN(10, 6, 0, 3),
	JUTE(10, 6, 0, 3),
	YANILLIAN(10, 7, 0, 3),
	FLAX(20, 4, 0, 3),
	KRANDORIAN(10, 8, 0, 3),
	WILDBLOOD(10, 9, 0, 3),
	HEMP(20, 5, 0, 3),
	COTTON(20, 6, 0, 3),
	GUAM(20, 5, 0, 3),
	MARRENTILL(20, 5, 0, 3),
	TARROMIN(20, 5, 0, 3),
	HARRALANDER(20, 5, 0, 3),
	RANARR(20, 5, 0, 3),
	TOADFLAX(20, 5, 0, 3),
	IRIT(20, 5, 0, 3),
	AVANTOE(20, 5, 0, 3),
	KWUARM(20, 5, 0, 3),
	HUASCA(20, 5, 0, 3),
	SNAPDRAGON(20, 5, 0, 3),
	CADANTINE(20, 5, 0, 3),
	LANTADYME(20, 5, 0, 3),
	DWARF_WEED(20, 5, 0, 3),
	TORSTOL(20, 5, 0, 3),
	GOUTWEED(20, 5, 0, 2),
	ANYHERB(20, 5, 0, 3),
	OAK(40, 5, 0, 1),
	WILLOW(40, 7, 0, 1),
	MAPLE(40, 9, 0, 1),
	YEW(40, 11, 0, 1),
	MAGIC(40, 13, 0, 1),
	APPLE(160, 7, 45, 7),
	BANANA(160, 7, 45, 7),
	ORANGE(160, 7, 45, 7),
	CURRY(160, 7, 45, 7),
	PINEAPPLE(160, 7, 45, 7),
	PAPAYA(160, 7, 45, 7),
	PALM(160, 7, 45, 7),
	DRAGONFRUIT(160, 7, 45, 7),
	CACTUS(80, 8, 20, 4),
	POTATO_CACTUS(10, 8, 5, 7),
	TEAK(640, 8, 0, 1),
	MAHOGANY(640, 9, 0, 1),
	CAMPHOR(640, 9, 0, 1),
	IRONWOOD(640, 9, 0, 1),
	ROSEWOOD(640, 10, 0, 1),
	ATTAS(640, 9, 0, 1),
	IASOR(640, 9, 0, 1),
	KRONOS(640, 9, 0, 1),
	ELKHORN_CORAL(40, 5, 0, 1),
	PILLAR_CORAL(40, 5, 0, 1),
	UMBRAL_CORAL(40, 5, 0, 1),
	SEAWEED(10, 5, 0, 4),
	GRAPE(5, 8, 0, 5),
	MUSHROOM(40, 7, 0, 7),
	BELLADONNA(80, 5, 0, 1),
	CALQUAT(160, 9, 0, 7),
	SPIRIT_TREE(320, 13, 0, 1),
	CELASTRUS(160, 6, 0, 4),
	REDWOOD(640, 11, 0, 1),
	HESPORI(640, 4, 0, 2),
	CRYSTAL_TREE(80, 7, 0, 1),
	COMPOST(40, 3, 0, 15),
	SUPERCOMPOST(40, 3, 0, 15),
	ROTTEN_TOMATO(40, 3, 0, 15),
	BIG_COMPOST(40, 3, 0, 30),
	BIG_SUPERCOMPOST(40, 3, 0, 30);

	private final int tickrate;
	private final int stages;
	private final int regrowTickrate;
	private final int harvestStages;
}
