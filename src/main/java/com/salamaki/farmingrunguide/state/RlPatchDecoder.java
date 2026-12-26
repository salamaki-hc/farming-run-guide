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

import com.salamaki.farmingrunguide.model.PatchType;

/** Varbit value to crop state, per patch type. Tables copied from RuneLite's PatchImplementation. */
final class RlPatchDecoder
{
	private RlPatchDecoder()
	{
	}

	/** Null when the value means nothing for this patch type. */
	static RlPatchState forVarbitValue(PatchType type, int value)
	{
		switch (type)
		{
			case HERB:
				return herb(value);
			case ALLOTMENT:
				return allotment(value);
			case FLOWER:
				return flower(value);
			case TREE:
				return tree(value);
			case FRUIT_TREE:
				return fruitTree(value);
			case HARDWOOD_TREE:
				return hardwoodTree(value);
			case CALQUAT:
				return calquat(value);
			case HOPS:
				return hops(value);
			default:
				return null;
		}
	}

	private static RlPatchState herb(int value)
	{
		if (value >= 0 && value <= 3)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3 - value);
		}
		if (value >= 4 && value <= 7)
		{
			return new RlPatchState(RlProduce.GUAM, RlCropState.GROWING, value - 4);
		}
		if (value >= 8 && value <= 10)
		{
			return new RlPatchState(RlProduce.GUAM, RlCropState.HARVESTABLE, 10 - value);
		}
		if (value >= 11 && value <= 14)
		{
			return new RlPatchState(RlProduce.MARRENTILL, RlCropState.GROWING, value - 11);
		}
		if (value >= 15 && value <= 17)
		{
			return new RlPatchState(RlProduce.MARRENTILL, RlCropState.HARVESTABLE, 17 - value);
		}
		if (value >= 18 && value <= 21)
		{
			return new RlPatchState(RlProduce.TARROMIN, RlCropState.GROWING, value - 18);
		}
		if (value >= 22 && value <= 24)
		{
			return new RlPatchState(RlProduce.TARROMIN, RlCropState.HARVESTABLE, 24 - value);
		}
		if (value >= 25 && value <= 28)
		{
			return new RlPatchState(RlProduce.HARRALANDER, RlCropState.GROWING, value - 25);
		}
		if (value >= 29 && value <= 31)
		{
			return new RlPatchState(RlProduce.HARRALANDER, RlCropState.HARVESTABLE, 31 - value);
		}
		if (value >= 32 && value <= 35)
		{
			return new RlPatchState(RlProduce.RANARR, RlCropState.GROWING, value - 32);
		}
		if (value >= 36 && value <= 38)
		{
			return new RlPatchState(RlProduce.RANARR, RlCropState.HARVESTABLE, 38 - value);
		}
		if (value >= 39 && value <= 42)
		{
			return new RlPatchState(RlProduce.TOADFLAX, RlCropState.GROWING, value - 39);
		}
		if (value >= 43 && value <= 45)
		{
			return new RlPatchState(RlProduce.TOADFLAX, RlCropState.HARVESTABLE, 45 - value);
		}
		if (value >= 46 && value <= 49)
		{
			return new RlPatchState(RlProduce.IRIT, RlCropState.GROWING, value - 46);
		}
		if (value >= 50 && value <= 52)
		{
			return new RlPatchState(RlProduce.IRIT, RlCropState.HARVESTABLE, 52 - value);
		}
		if (value >= 53 && value <= 56)
		{
			return new RlPatchState(RlProduce.AVANTOE, RlCropState.GROWING, value - 53);
		}
		if (value >= 57 && value <= 59)
		{
			return new RlPatchState(RlProduce.AVANTOE, RlCropState.HARVESTABLE, 59 - value);
		}
		if (value >= 60 && value <= 63)
		{
			return new RlPatchState(RlProduce.HUASCA, RlCropState.GROWING, value - 60);
		}
		if (value >= 64 && value <= 66)
		{
			return new RlPatchState(RlProduce.HUASCA, RlCropState.HARVESTABLE, 66 - value);
		}
		if (value == 67)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 68 && value <= 71)
		{
			return new RlPatchState(RlProduce.KWUARM, RlCropState.GROWING, value - 68);
		}
		if (value >= 72 && value <= 74)
		{
			return new RlPatchState(RlProduce.KWUARM, RlCropState.HARVESTABLE, 74 - value);
		}
		if (value >= 75 && value <= 78)
		{
			return new RlPatchState(RlProduce.SNAPDRAGON, RlCropState.GROWING, value - 75);
		}
		if (value >= 79 && value <= 81)
		{
			return new RlPatchState(RlProduce.SNAPDRAGON, RlCropState.HARVESTABLE, 81 - value);
		}
		if (value >= 82 && value <= 85)
		{
			return new RlPatchState(RlProduce.CADANTINE, RlCropState.GROWING, value - 82);
		}
		if (value >= 86 && value <= 88)
		{
			return new RlPatchState(RlProduce.CADANTINE, RlCropState.HARVESTABLE, 88 - value);
		}
		if (value >= 89 && value <= 92)
		{
			return new RlPatchState(RlProduce.LANTADYME, RlCropState.GROWING, value - 89);
		}
		if (value >= 93 && value <= 95)
		{
			return new RlPatchState(RlProduce.LANTADYME, RlCropState.HARVESTABLE, 95 - value);
		}
		if (value >= 96 && value <= 99)
		{
			return new RlPatchState(RlProduce.DWARF_WEED, RlCropState.GROWING, value - 96);
		}
		if (value >= 100 && value <= 102)
		{
			return new RlPatchState(RlProduce.DWARF_WEED, RlCropState.HARVESTABLE, 102 - value);
		}
		if (value >= 103 && value <= 106)
		{
			return new RlPatchState(RlProduce.TORSTOL, RlCropState.GROWING, value - 103);
		}
		if (value >= 107 && value <= 109)
		{
			return new RlPatchState(RlProduce.TORSTOL, RlCropState.HARVESTABLE, 109 - value);
		}
		if (value >= 128 && value <= 130)
		{
			return new RlPatchState(RlProduce.GUAM, RlCropState.DISEASED, value - 127);
		}
		if (value >= 131 && value <= 133)
		{
			return new RlPatchState(RlProduce.MARRENTILL, RlCropState.DISEASED, value - 130);
		}
		if (value >= 134 && value <= 136)
		{
			return new RlPatchState(RlProduce.TARROMIN, RlCropState.DISEASED, value - 133);
		}
		if (value >= 137 && value <= 139)
		{
			return new RlPatchState(RlProduce.HARRALANDER, RlCropState.DISEASED, value - 136);
		}
		if (value >= 140 && value <= 142)
		{
			return new RlPatchState(RlProduce.RANARR, RlCropState.DISEASED, value - 139);
		}
		if (value >= 143 && value <= 145)
		{
			return new RlPatchState(RlProduce.TOADFLAX, RlCropState.DISEASED, value - 142);
		}
		if (value >= 146 && value <= 148)
		{
			return new RlPatchState(RlProduce.IRIT, RlCropState.DISEASED, value - 145);
		}
		if (value >= 149 && value <= 151)
		{
			return new RlPatchState(RlProduce.AVANTOE, RlCropState.DISEASED, value - 148);
		}
		if (value >= 152 && value <= 154)
		{
			return new RlPatchState(RlProduce.KWUARM, RlCropState.DISEASED, value - 151);
		}
		if (value >= 155 && value <= 157)
		{
			return new RlPatchState(RlProduce.SNAPDRAGON, RlCropState.DISEASED, value - 154);
		}
		if (value >= 158 && value <= 160)
		{
			return new RlPatchState(RlProduce.CADANTINE, RlCropState.DISEASED, value - 157);
		}
		if (value >= 161 && value <= 163)
		{
			return new RlPatchState(RlProduce.LANTADYME, RlCropState.DISEASED, value - 160);
		}
		if (value >= 164 && value <= 166)
		{
			return new RlPatchState(RlProduce.DWARF_WEED, RlCropState.DISEASED, value - 163);
		}
		if (value >= 167 && value <= 169)
		{
			return new RlPatchState(RlProduce.TORSTOL, RlCropState.DISEASED, value - 166);
		}
		if (value >= 170 && value <= 172)
		{
			return new RlPatchState(RlProduce.ANYHERB, RlCropState.DEAD, value - 169);
		}
		if (value >= 173 && value <= 175)
		{
			return new RlPatchState(RlProduce.HUASCA, RlCropState.DISEASED, value - 172);
		}
		if (value >= 176 && value <= 191)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 192 && value <= 195)
		{
			return new RlPatchState(RlProduce.GOUTWEED, RlCropState.GROWING, value - 192);
		}
		if (value >= 196 && value <= 197)
		{
			return new RlPatchState(RlProduce.GOUTWEED, RlCropState.HARVESTABLE, 197 - value);
		}
		if (value >= 198 && value <= 200)
		{
			return new RlPatchState(RlProduce.GOUTWEED, RlCropState.DISEASED, value - 197);
		}
		if (value >= 201 && value <= 203)
		{
			return new RlPatchState(RlProduce.GOUTWEED, RlCropState.DEAD, value - 200);
		}
		if (value >= 204 && value <= 219)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 221 && value <= 255)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		return null;
	}

	private static RlPatchState allotment(int value)
	{
		if (value >= 0 && value <= 3)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3 - value);
		}
		if (value >= 4 && value <= 5)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 6 && value <= 9)
		{
			return new RlPatchState(RlProduce.POTATO, RlCropState.GROWING, value - 6);
		}
		if (value >= 10 && value <= 12)
		{
			return new RlPatchState(RlProduce.POTATO, RlCropState.HARVESTABLE, value - 10);
		}
		if (value >= 13 && value <= 16)
		{
			return new RlPatchState(RlProduce.ONION, RlCropState.GROWING, value - 13);
		}
		if (value >= 17 && value <= 19)
		{
			return new RlPatchState(RlProduce.ONION, RlCropState.HARVESTABLE, value - 17);
		}
		if (value >= 20 && value <= 23)
		{
			return new RlPatchState(RlProduce.CABBAGE, RlCropState.GROWING, value - 20);
		}
		if (value >= 24 && value <= 26)
		{
			return new RlPatchState(RlProduce.CABBAGE, RlCropState.HARVESTABLE, value - 24);
		}
		if (value >= 27 && value <= 30)
		{
			return new RlPatchState(RlProduce.TOMATO, RlCropState.GROWING, value - 27);
		}
		if (value >= 31 && value <= 33)
		{
			return new RlPatchState(RlProduce.TOMATO, RlCropState.HARVESTABLE, value - 31);
		}
		if (value >= 34 && value <= 39)
		{
			return new RlPatchState(RlProduce.SWEETCORN, RlCropState.GROWING, value - 34);
		}
		if (value >= 40 && value <= 42)
		{
			return new RlPatchState(RlProduce.SWEETCORN, RlCropState.HARVESTABLE, value - 40);
		}
		if (value >= 43 && value <= 48)
		{
			return new RlPatchState(RlProduce.STRAWBERRY, RlCropState.GROWING, value - 43);
		}
		if (value >= 49 && value <= 51)
		{
			return new RlPatchState(RlProduce.STRAWBERRY, RlCropState.HARVESTABLE, value - 49);
		}
		if (value >= 52 && value <= 59)
		{
			return new RlPatchState(RlProduce.WATERMELON, RlCropState.GROWING, value - 52);
		}
		if (value >= 60 && value <= 62)
		{
			return new RlPatchState(RlProduce.WATERMELON, RlCropState.HARVESTABLE, value - 60);
		}
		if (value >= 63 && value <= 69)
		{
			return new RlPatchState(RlProduce.SNAPE_GRASS, RlCropState.GROWING, value - 63);
		}
		if (value >= 70 && value <= 73)
		{
			return new RlPatchState(RlProduce.POTATO, RlCropState.GROWING, value - 70);
		}
		if (value >= 74 && value <= 76)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 77 && value <= 80)
		{
			return new RlPatchState(RlProduce.ONION, RlCropState.GROWING, value - 77);
		}
		if (value >= 81 && value <= 83)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 84 && value <= 87)
		{
			return new RlPatchState(RlProduce.CABBAGE, RlCropState.GROWING, value - 84);
		}
		if (value >= 88 && value <= 90)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 91 && value <= 94)
		{
			return new RlPatchState(RlProduce.TOMATO, RlCropState.GROWING, value - 91);
		}
		if (value >= 95 && value <= 97)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 98 && value <= 103)
		{
			return new RlPatchState(RlProduce.SWEETCORN, RlCropState.GROWING, value - 98);
		}
		if (value >= 104 && value <= 106)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 107 && value <= 112)
		{
			return new RlPatchState(RlProduce.STRAWBERRY, RlCropState.GROWING, value - 107);
		}
		if (value >= 113 && value <= 115)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 116 && value <= 123)
		{
			return new RlPatchState(RlProduce.WATERMELON, RlCropState.GROWING, value - 116);
		}
		if (value >= 124 && value <= 127)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 128 && value <= 134)
		{
			return new RlPatchState(RlProduce.SNAPE_GRASS, RlCropState.GROWING, value - 128);
		}
		if (value >= 135 && value <= 137)
		{
			return new RlPatchState(RlProduce.POTATO, RlCropState.DISEASED, value - 134);
		}
		if (value >= 138 && value <= 140)
		{
			return new RlPatchState(RlProduce.SNAPE_GRASS, RlCropState.HARVESTABLE, value - 138);
		}
		if (value == 141)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 142 && value <= 144)
		{
			return new RlPatchState(RlProduce.ONION, RlCropState.DISEASED, value - 141);
		}
		if (value >= 145 && value <= 148)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 149 && value <= 151)
		{
			return new RlPatchState(RlProduce.CABBAGE, RlCropState.DISEASED, value - 148);
		}
		if (value >= 152 && value <= 155)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 156 && value <= 158)
		{
			return new RlPatchState(RlProduce.TOMATO, RlCropState.DISEASED, value - 155);
		}
		if (value >= 159 && value <= 162)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 163 && value <= 167)
		{
			return new RlPatchState(RlProduce.SWEETCORN, RlCropState.DISEASED, value - 162);
		}
		if (value >= 168 && value <= 171)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 172 && value <= 176)
		{
			return new RlPatchState(RlProduce.STRAWBERRY, RlCropState.DISEASED, value - 171);
		}
		if (value >= 177 && value <= 180)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 181 && value <= 187)
		{
			return new RlPatchState(RlProduce.WATERMELON, RlCropState.DISEASED, value - 180);
		}
		if (value >= 188 && value <= 192)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 193 && value <= 195)
		{
			return new RlPatchState(RlProduce.SNAPE_GRASS, RlCropState.DEAD, value - 192);
		}
		if (value >= 196 && value <= 198)
		{
			return new RlPatchState(RlProduce.SNAPE_GRASS, RlCropState.DISEASED, value - 195);
		}
		if (value >= 199 && value <= 201)
		{
			return new RlPatchState(RlProduce.POTATO, RlCropState.DEAD, value - 198);
		}
		if (value >= 202 && value <= 204)
		{
			return new RlPatchState(RlProduce.SNAPE_GRASS, RlCropState.DISEASED, 3 + value - 201);
		}
		if (value == 205)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 206 && value <= 208)
		{
			return new RlPatchState(RlProduce.ONION, RlCropState.DEAD, value - 205);
		}
		if (value >= 209 && value <= 211)
		{
			return new RlPatchState(RlProduce.SNAPE_GRASS, RlCropState.DEAD, 3 + value - 208);
		}
		if (value == 212)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 213 && value <= 215)
		{
			return new RlPatchState(RlProduce.CABBAGE, RlCropState.DEAD, value - 212);
		}
		if (value >= 216 && value <= 219)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 220 && value <= 222)
		{
			return new RlPatchState(RlProduce.TOMATO, RlCropState.DEAD, value - 219);
		}
		if (value >= 223 && value <= 226)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 227 && value <= 231)
		{
			return new RlPatchState(RlProduce.SWEETCORN, RlCropState.DEAD, value - 226);
		}
		if (value >= 232 && value <= 235)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 236 && value <= 240)
		{
			return new RlPatchState(RlProduce.STRAWBERRY, RlCropState.DEAD, value - 235);
		}
		if (value >= 241 && value <= 244)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 245 && value <= 251)
		{
			return new RlPatchState(RlProduce.WATERMELON, RlCropState.DEAD, value - 244);
		}
		if (value >= 252 && value <= 255)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		return null;
	}

	private static RlPatchState flower(int value)
	{
		if (value >= 0 && value <= 3)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3 - value);
		}
		if (value >= 4 && value <= 7)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 8 && value <= 11)
		{
			return new RlPatchState(RlProduce.MARIGOLD, RlCropState.GROWING, value - 8);
		}
		if (value == 12)
		{
			return new RlPatchState(RlProduce.MARIGOLD, RlCropState.HARVESTABLE, 0);
		}
		if (value >= 13 && value <= 16)
		{
			return new RlPatchState(RlProduce.ROSEMARY, RlCropState.GROWING, value - 13);
		}
		if (value == 17)
		{
			return new RlPatchState(RlProduce.ROSEMARY, RlCropState.HARVESTABLE, 0);
		}
		if (value >= 18 && value <= 21)
		{
			return new RlPatchState(RlProduce.NASTURTIUM, RlCropState.GROWING, value - 18);
		}
		if (value == 22)
		{
			return new RlPatchState(RlProduce.NASTURTIUM, RlCropState.HARVESTABLE, 0);
		}
		if (value >= 23 && value <= 26)
		{
			return new RlPatchState(RlProduce.WOAD, RlCropState.GROWING, value - 23);
		}
		if (value == 27)
		{
			return new RlPatchState(RlProduce.WOAD, RlCropState.HARVESTABLE, 0);
		}
		if (value >= 28 && value <= 31)
		{
			return new RlPatchState(RlProduce.LIMPWURT, RlCropState.GROWING, value - 28);
		}
		if (value == 32)
		{
			return new RlPatchState(RlProduce.LIMPWURT, RlCropState.HARVESTABLE, 0);
		}
		if (value >= 33 && value <= 35)
		{
			return new RlPatchState(RlProduce.SCARECROW, RlCropState.GROWING, 35 - value);
		}
		if (value == 36)
		{
			return new RlPatchState(RlProduce.SCARECROW, RlCropState.GROWING, 0);
		}
		if (value >= 37 && value <= 40)
		{
			return new RlPatchState(RlProduce.WHITE_LILY, RlCropState.GROWING, value - 37);
		}
		if (value == 41)
		{
			return new RlPatchState(RlProduce.WHITE_LILY, RlCropState.HARVESTABLE, 0);
		}
		if (value >= 42 && value <= 71)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 72 && value <= 75)
		{
			return new RlPatchState(RlProduce.MARIGOLD, RlCropState.GROWING, value - 72);
		}
		if (value == 76)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 77 && value <= 80)
		{
			return new RlPatchState(RlProduce.ROSEMARY, RlCropState.GROWING, value - 77);
		}
		if (value == 81)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 82 && value <= 85)
		{
			return new RlPatchState(RlProduce.NASTURTIUM, RlCropState.GROWING, value - 82);
		}
		if (value == 86)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 87 && value <= 90)
		{
			return new RlPatchState(RlProduce.WOAD, RlCropState.GROWING, value - 87);
		}
		if (value == 91)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 92 && value <= 95)
		{
			return new RlPatchState(RlProduce.LIMPWURT, RlCropState.GROWING, value - 92);
		}
		if (value >= 96 && value <= 100)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 101 && value <= 104)
		{
			return new RlPatchState(RlProduce.WHITE_LILY, RlCropState.GROWING, value - 101);
		}
		if (value >= 105 && value <= 136)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 137 && value <= 139)
		{
			return new RlPatchState(RlProduce.MARIGOLD, RlCropState.DISEASED, value - 136);
		}
		if (value >= 140 && value <= 141)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 142 && value <= 144)
		{
			return new RlPatchState(RlProduce.ROSEMARY, RlCropState.DISEASED, value - 141);
		}
		if (value >= 145 && value <= 146)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 147 && value <= 149)
		{
			return new RlPatchState(RlProduce.NASTURTIUM, RlCropState.DISEASED, value - 146);
		}
		if (value >= 150 && value <= 151)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 152 && value <= 154)
		{
			return new RlPatchState(RlProduce.WOAD, RlCropState.DISEASED, value - 151);
		}
		if (value >= 155 && value <= 156)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 157 && value <= 159)
		{
			return new RlPatchState(RlProduce.LIMPWURT, RlCropState.DISEASED, value - 156);
		}
		if (value >= 160 && value <= 165)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 166 && value <= 168)
		{
			return new RlPatchState(RlProduce.WHITE_LILY, RlCropState.DISEASED, value - 165);
		}
		if (value >= 169 && value <= 200)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 201 && value <= 204)
		{
			return new RlPatchState(RlProduce.MARIGOLD, RlCropState.DEAD, value - 200);
		}
		if (value == 205)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 206 && value <= 209)
		{
			return new RlPatchState(RlProduce.ROSEMARY, RlCropState.DEAD, value - 205);
		}
		if (value == 210)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 211 && value <= 214)
		{
			return new RlPatchState(RlProduce.NASTURTIUM, RlCropState.DEAD, value - 210);
		}
		if (value == 215)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 216 && value <= 219)
		{
			return new RlPatchState(RlProduce.WOAD, RlCropState.DEAD, value - 215);
		}
		if (value == 220)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 221 && value <= 224)
		{
			return new RlPatchState(RlProduce.LIMPWURT, RlCropState.DEAD, value - 220);
		}
		if (value >= 225 && value <= 229)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 230 && value <= 233)
		{
			return new RlPatchState(RlProduce.WHITE_LILY, RlCropState.DEAD, value - 229);
		}
		if (value >= 234 && value <= 255)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		return null;
	}

	private static RlPatchState tree(int value)
	{
		if (value >= 0 && value <= 3)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3 - value);
		}
		if (value >= 4 && value <= 7)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 8 && value <= 11)
		{
			return new RlPatchState(RlProduce.OAK, RlCropState.GROWING, value - 8);
		}
		if (value == 12)
		{
			return new RlPatchState(RlProduce.OAK, RlCropState.GROWING, RlProduce.OAK.getStages() - 1);
		}
		if (value == 13)
		{
			return new RlPatchState(RlProduce.OAK, RlCropState.HARVESTABLE, 0);
		}
		if (value == 14)
		{
			return new RlPatchState(RlProduce.OAK, RlCropState.HARVESTABLE, 0);
		}
		if (value >= 15 && value <= 20)
		{
			return new RlPatchState(RlProduce.WILLOW, RlCropState.GROWING, value - 15);
		}
		if (value == 21)
		{
			return new RlPatchState(RlProduce.WILLOW, RlCropState.GROWING, RlProduce.WILLOW.getStages() - 1);
		}
		if (value == 22)
		{
			return new RlPatchState(RlProduce.WILLOW, RlCropState.HARVESTABLE, 0);
		}
		if (value == 23)
		{
			return new RlPatchState(RlProduce.WILLOW, RlCropState.HARVESTABLE, 0);
		}
		if (value >= 24 && value <= 31)
		{
			return new RlPatchState(RlProduce.MAPLE, RlCropState.GROWING, value - 24);
		}
		if (value == 32)
		{
			return new RlPatchState(RlProduce.MAPLE, RlCropState.GROWING, RlProduce.MAPLE.getStages() - 1);
		}
		if (value == 33)
		{
			return new RlPatchState(RlProduce.MAPLE, RlCropState.HARVESTABLE, 0);
		}
		if (value == 34)
		{
			return new RlPatchState(RlProduce.MAPLE, RlCropState.HARVESTABLE, 0);
		}
		if (value >= 35 && value <= 44)
		{
			return new RlPatchState(RlProduce.YEW, RlCropState.GROWING, value - 35);
		}
		if (value == 45)
		{
			return new RlPatchState(RlProduce.YEW, RlCropState.GROWING, RlProduce.YEW.getStages() - 1);
		}
		if (value == 46)
		{
			return new RlPatchState(RlProduce.YEW, RlCropState.HARVESTABLE, 0);
		}
		if (value == 47)
		{
			return new RlPatchState(RlProduce.YEW, RlCropState.HARVESTABLE, 0);
		}
		if (value >= 48 && value <= 59)
		{
			return new RlPatchState(RlProduce.MAGIC, RlCropState.GROWING, value - 48);
		}
		if (value == 60)
		{
			return new RlPatchState(RlProduce.MAGIC, RlCropState.GROWING, RlProduce.MAGIC.getStages() - 1);
		}
		if (value == 61)
		{
			return new RlPatchState(RlProduce.MAGIC, RlCropState.HARVESTABLE, 0);
		}
		if (value == 62)
		{
			return new RlPatchState(RlProduce.MAGIC, RlCropState.HARVESTABLE, 0);
		}
		if (value >= 63 && value <= 72)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 73 && value <= 75)
		{
			return new RlPatchState(RlProduce.OAK, RlCropState.DISEASED, value - 72);
		}
		if (value == 77)
		{
			return new RlPatchState(RlProduce.OAK, RlCropState.DISEASED, 4);
		}
		if (value >= 78 && value <= 79)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 80 && value <= 84)
		{
			return new RlPatchState(RlProduce.WILLOW, RlCropState.DISEASED, value - 79);
		}
		if (value == 86)
		{
			return new RlPatchState(RlProduce.WILLOW, RlCropState.DISEASED, 6);
		}
		if (value >= 87 && value <= 88)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 89 && value <= 95)
		{
			return new RlPatchState(RlProduce.MAPLE, RlCropState.DISEASED, value - 88);
		}
		if (value == 97)
		{
			return new RlPatchState(RlProduce.MAPLE, RlCropState.DISEASED, 8);
		}
		if (value >= 98 && value <= 99)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 100 && value <= 108)
		{
			return new RlPatchState(RlProduce.YEW, RlCropState.DISEASED, value - 99);
		}
		if (value == 110)
		{
			return new RlPatchState(RlProduce.YEW, RlCropState.DISEASED, 10);
		}
		if (value >= 111 && value <= 112)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 113 && value <= 123)
		{
			return new RlPatchState(RlProduce.MAGIC, RlCropState.DISEASED, value - 112);
		}
		if (value == 125)
		{
			return new RlPatchState(RlProduce.MAGIC, RlCropState.DISEASED, 12);
		}
		if (value >= 126 && value <= 136)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 137 && value <= 139)
		{
			return new RlPatchState(RlProduce.OAK, RlCropState.DEAD, value - 136);
		}
		if (value == 141)
		{
			return new RlPatchState(RlProduce.OAK, RlCropState.DEAD, 4);
		}
		if (value >= 142 && value <= 143)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 144 && value <= 148)
		{
			return new RlPatchState(RlProduce.WILLOW, RlCropState.DEAD, value - 143);
		}
		if (value == 150)
		{
			return new RlPatchState(RlProduce.WILLOW, RlCropState.DEAD, 6);
		}
		if (value >= 151 && value <= 152)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 153 && value <= 159)
		{
			return new RlPatchState(RlProduce.MAPLE, RlCropState.DEAD, value - 152);
		}
		if (value == 161)
		{
			return new RlPatchState(RlProduce.MAPLE, RlCropState.DEAD, 8);
		}
		if (value >= 162 && value <= 163)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 164 && value <= 172)
		{
			return new RlPatchState(RlProduce.YEW, RlCropState.DEAD, value - 163);
		}
		if (value == 174)
		{
			return new RlPatchState(RlProduce.YEW, RlCropState.DEAD, 10);
		}
		if (value >= 175 && value <= 176)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 177 && value <= 187)
		{
			return new RlPatchState(RlProduce.MAGIC, RlCropState.DEAD, value - 176);
		}
		if (value == 189)
		{
			return new RlPatchState(RlProduce.MAGIC, RlCropState.DEAD, 12);
		}
		if (value >= 190 && value <= 191)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 192 && value <= 197)
		{
			return new RlPatchState(RlProduce.WILLOW, RlCropState.HARVESTABLE, 0);
		}
		if (value >= 198 && value <= 255)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		return null;
	}

	private static RlPatchState fruitTree(int value)
	{
		if (value >= 0 && value <= 3)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3 - value);
		}
		if (value >= 4 && value <= 7)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 8 && value <= 13)
		{
			return new RlPatchState(RlProduce.APPLE, RlCropState.GROWING, value - 8);
		}
		if (value >= 14 && value <= 20)
		{
			return new RlPatchState(RlProduce.APPLE, RlCropState.HARVESTABLE, value - 14);
		}
		if (value >= 21 && value <= 26)
		{
			return new RlPatchState(RlProduce.APPLE, RlCropState.DISEASED, value - 20);
		}
		if (value >= 27 && value <= 32)
		{
			return new RlPatchState(RlProduce.APPLE, RlCropState.DEAD, value - 26);
		}
		if (value == 33)
		{
			return new RlPatchState(RlProduce.APPLE, RlCropState.HARVESTABLE, 0);
		}
		if (value == 34)
		{
			return new RlPatchState(RlProduce.APPLE, RlCropState.GROWING, RlProduce.APPLE.getStages() - 1);
		}
		if (value >= 35 && value <= 40)
		{
			return new RlPatchState(RlProduce.BANANA, RlCropState.GROWING, value - 35);
		}
		if (value >= 41 && value <= 47)
		{
			return new RlPatchState(RlProduce.BANANA, RlCropState.HARVESTABLE, value - 41);
		}
		if (value >= 48 && value <= 53)
		{
			return new RlPatchState(RlProduce.BANANA, RlCropState.DISEASED, value - 47);
		}
		if (value >= 54 && value <= 59)
		{
			return new RlPatchState(RlProduce.BANANA, RlCropState.DEAD, value - 53);
		}
		if (value == 60)
		{
			return new RlPatchState(RlProduce.BANANA, RlCropState.HARVESTABLE, 0);
		}
		if (value == 61)
		{
			return new RlPatchState(RlProduce.BANANA, RlCropState.GROWING, RlProduce.BANANA.getStages() - 1);
		}
		if (value >= 62 && value <= 71)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 72 && value <= 77)
		{
			return new RlPatchState(RlProduce.ORANGE, RlCropState.GROWING, value - 72);
		}
		if (value >= 78 && value <= 84)
		{
			return new RlPatchState(RlProduce.ORANGE, RlCropState.HARVESTABLE, value - 78);
		}
		if (value >= 85 && value <= 89)
		{
			return new RlPatchState(RlProduce.ORANGE, RlCropState.DISEASED, value - 84);
		}
		if (value == 90)
		{
			return new RlPatchState(RlProduce.ORANGE, RlCropState.DISEASED, 6);
		}
		if (value >= 91 && value <= 96)
		{
			return new RlPatchState(RlProduce.ORANGE, RlCropState.DEAD, value - 90);
		}
		if (value == 97)
		{
			return new RlPatchState(RlProduce.ORANGE, RlCropState.HARVESTABLE, 0);
		}
		if (value == 98)
		{
			return new RlPatchState(RlProduce.ORANGE, RlCropState.GROWING, RlProduce.ORANGE.getStages() - 1);
		}
		if (value >= 99 && value <= 104)
		{
			return new RlPatchState(RlProduce.CURRY, RlCropState.GROWING, value - 99);
		}
		if (value >= 105 && value <= 111)
		{
			return new RlPatchState(RlProduce.CURRY, RlCropState.HARVESTABLE, value - 105);
		}
		if (value >= 112 && value <= 117)
		{
			return new RlPatchState(RlProduce.CURRY, RlCropState.DISEASED, value - 111);
		}
		if (value >= 118 && value <= 123)
		{
			return new RlPatchState(RlProduce.CURRY, RlCropState.DEAD, value - 117);
		}
		if (value == 124)
		{
			return new RlPatchState(RlProduce.CURRY, RlCropState.HARVESTABLE, 0);
		}
		if (value == 125)
		{
			return new RlPatchState(RlProduce.CURRY, RlCropState.GROWING, RlProduce.CURRY.getStages() - 1);
		}
		if (value >= 126 && value <= 135)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 136 && value <= 141)
		{
			return new RlPatchState(RlProduce.PINEAPPLE, RlCropState.GROWING, value - 136);
		}
		if (value >= 142 && value <= 148)
		{
			return new RlPatchState(RlProduce.PINEAPPLE, RlCropState.HARVESTABLE, value - 142);
		}
		if (value >= 149 && value <= 154)
		{
			return new RlPatchState(RlProduce.PINEAPPLE, RlCropState.DISEASED, value - 148);
		}
		if (value >= 155 && value <= 160)
		{
			return new RlPatchState(RlProduce.PINEAPPLE, RlCropState.DEAD, value - 154);
		}
		if (value == 161)
		{
			return new RlPatchState(RlProduce.PINEAPPLE, RlCropState.HARVESTABLE, 0);
		}
		if (value == 162)
		{
			return new RlPatchState(RlProduce.PINEAPPLE, RlCropState.GROWING, RlProduce.PINEAPPLE.getStages() - 1);
		}
		if (value >= 163 && value <= 168)
		{
			return new RlPatchState(RlProduce.PAPAYA, RlCropState.GROWING, value - 163);
		}
		if (value >= 169 && value <= 175)
		{
			return new RlPatchState(RlProduce.PAPAYA, RlCropState.HARVESTABLE, value - 169);
		}
		if (value >= 176 && value <= 181)
		{
			return new RlPatchState(RlProduce.PAPAYA, RlCropState.DISEASED, value - 175);
		}
		if (value >= 182 && value <= 187)
		{
			return new RlPatchState(RlProduce.PAPAYA, RlCropState.DEAD, value - 181);
		}
		if (value == 188)
		{
			return new RlPatchState(RlProduce.PAPAYA, RlCropState.HARVESTABLE, 0);
		}
		if (value == 189)
		{
			return new RlPatchState(RlProduce.PAPAYA, RlCropState.GROWING, RlProduce.PAPAYA.getStages() - 1);
		}
		if (value >= 190 && value <= 199)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 200 && value <= 205)
		{
			return new RlPatchState(RlProduce.PALM, RlCropState.GROWING, value - 200);
		}
		if (value >= 206 && value <= 212)
		{
			return new RlPatchState(RlProduce.PALM, RlCropState.HARVESTABLE, value - 206);
		}
		if (value >= 213 && value <= 218)
		{
			return new RlPatchState(RlProduce.PALM, RlCropState.DISEASED, value - 212);
		}
		if (value >= 219 && value <= 224)
		{
			return new RlPatchState(RlProduce.PALM, RlCropState.DEAD, value - 218);
		}
		if (value == 225)
		{
			return new RlPatchState(RlProduce.PALM, RlCropState.HARVESTABLE, 0);
		}
		if (value == 226)
		{
			return new RlPatchState(RlProduce.PALM, RlCropState.GROWING, RlProduce.PALM.getStages() - 1);
		}
		if (value >= 227 && value <= 232)
		{
			return new RlPatchState(RlProduce.DRAGONFRUIT, RlCropState.GROWING, value - 227);
		}
		if (value >= 233 && value <= 239)
		{
			return new RlPatchState(RlProduce.DRAGONFRUIT, RlCropState.HARVESTABLE, value - 233);
		}
		if (value >= 240 && value <= 245)
		{
			return new RlPatchState(RlProduce.DRAGONFRUIT, RlCropState.DISEASED, value - 239);
		}
		if (value >= 246 && value <= 251)
		{
			return new RlPatchState(RlProduce.DRAGONFRUIT, RlCropState.DEAD, value - 245);
		}
		if (value == 252)
		{
			return new RlPatchState(RlProduce.DRAGONFRUIT, RlCropState.HARVESTABLE, 0);
		}
		if (value == 253)
		{
			return new RlPatchState(RlProduce.DRAGONFRUIT, RlCropState.GROWING, RlProduce.DRAGONFRUIT.getStages() - 1);
		}
		if (value >= 254 && value <= 255)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		return null;
	}

	private static RlPatchState hardwoodTree(int value)
	{
		if (value >= 0 && value <= 3)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3 - value);
		}
		if (value >= 4 && value <= 7)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 8 && value <= 14)
		{
			return new RlPatchState(RlProduce.TEAK, RlCropState.GROWING, value - 8);
		}
		if (value == 15)
		{
			return new RlPatchState(RlProduce.TEAK, RlCropState.GROWING, RlProduce.TEAK.getStages() - 1);
		}
		if (value == 16)
		{
			return new RlPatchState(RlProduce.TEAK, RlCropState.HARVESTABLE, 0);
		}
		if (value == 17)
		{
			return new RlPatchState(RlProduce.TEAK, RlCropState.HARVESTABLE, 0);
		}
		if (value >= 18 && value <= 23)
		{
			return new RlPatchState(RlProduce.TEAK, RlCropState.DISEASED, value - 17);
		}
		if (value >= 24 && value <= 29)
		{
			return new RlPatchState(RlProduce.TEAK, RlCropState.DEAD, value - 23);
		}
		if (value >= 30 && value <= 37)
		{
			return new RlPatchState(RlProduce.MAHOGANY, RlCropState.GROWING, value - 30);
		}
		if (value == 38)
		{
			return new RlPatchState(RlProduce.MAHOGANY, RlCropState.GROWING, RlProduce.MAHOGANY.getStages() - 1);
		}
		if (value == 39)
		{
			return new RlPatchState(RlProduce.MAHOGANY, RlCropState.HARVESTABLE, 0);
		}
		if (value == 40)
		{
			return new RlPatchState(RlProduce.MAHOGANY, RlCropState.HARVESTABLE, 0);
		}
		if (value >= 41 && value <= 47)
		{
			return new RlPatchState(RlProduce.MAHOGANY, RlCropState.DISEASED, value - 40);
		}
		if (value >= 48 && value <= 54)
		{
			return new RlPatchState(RlProduce.MAHOGANY, RlCropState.DEAD, value - 47);
		}
		if (value >= 55 && value <= 62)
		{
			return new RlPatchState(RlProduce.CAMPHOR, RlCropState.GROWING, value - 55);
		}
		if (value == 63)
		{
			return new RlPatchState(RlProduce.CAMPHOR, RlCropState.GROWING, RlProduce.CAMPHOR.getStages() - 1);
		}
		if (value == 64)
		{
			return new RlPatchState(RlProduce.CAMPHOR, RlCropState.HARVESTABLE, 0);
		}
		if (value == 65)
		{
			return new RlPatchState(RlProduce.CAMPHOR, RlCropState.HARVESTABLE, 0);
		}
		if (value >= 66 && value <= 72)
		{
			return new RlPatchState(RlProduce.CAMPHOR, RlCropState.DISEASED, value - 65);
		}
		if (value >= 73 && value <= 79)
		{
			return new RlPatchState(RlProduce.CAMPHOR, RlCropState.DEAD, value - 72);
		}
		if (value >= 80 && value <= 87)
		{
			return new RlPatchState(RlProduce.IRONWOOD, RlCropState.GROWING, value - 80);
		}
		if (value == 88)
		{
			return new RlPatchState(RlProduce.IRONWOOD, RlCropState.GROWING, RlProduce.IRONWOOD.getStages() - 1);
		}
		if (value == 89)
		{
			return new RlPatchState(RlProduce.IRONWOOD, RlCropState.HARVESTABLE, 0);
		}
		if (value == 90)
		{
			return new RlPatchState(RlProduce.IRONWOOD, RlCropState.HARVESTABLE, 0);
		}
		if (value >= 91 && value <= 97)
		{
			return new RlPatchState(RlProduce.IRONWOOD, RlCropState.DISEASED, value - 90);
		}
		if (value >= 98 && value <= 104)
		{
			return new RlPatchState(RlProduce.IRONWOOD, RlCropState.DEAD, value - 97);
		}
		if (value >= 105 && value <= 113)
		{
			return new RlPatchState(RlProduce.ROSEWOOD, RlCropState.GROWING, value - 105);
		}
		if (value == 114)
		{
			return new RlPatchState(RlProduce.ROSEWOOD, RlCropState.GROWING, RlProduce.ROSEWOOD.getStages() - 1);
		}
		if (value == 115)
		{
			return new RlPatchState(RlProduce.ROSEWOOD, RlCropState.HARVESTABLE, 0);
		}
		if (value == 116)
		{
			return new RlPatchState(RlProduce.ROSEWOOD, RlCropState.HARVESTABLE, 0);
		}
		if (value >= 117 && value <= 124)
		{
			return new RlPatchState(RlProduce.ROSEWOOD, RlCropState.DISEASED, value - 116);
		}
		if (value >= 125 && value <= 132)
		{
			return new RlPatchState(RlProduce.ROSEWOOD, RlCropState.DEAD, value - 124);
		}
		if (value >= 133 && value <= 255)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		return null;
	}

	private static RlPatchState calquat(int value)
	{
		if (value >= 0 && value <= 3)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3 - value);
		}
		if (value >= 4 && value <= 11)
		{
			return new RlPatchState(RlProduce.CALQUAT, RlCropState.GROWING, value - 4);
		}
		if (value >= 12 && value <= 18)
		{
			return new RlPatchState(RlProduce.CALQUAT, RlCropState.HARVESTABLE, value - 12);
		}
		if (value >= 19 && value <= 25)
		{
			return new RlPatchState(RlProduce.CALQUAT, RlCropState.DISEASED, value - 18);
		}
		if (value >= 26 && value <= 33)
		{
			return new RlPatchState(RlProduce.CALQUAT, RlCropState.DEAD, value - 25);
		}
		if (value == 34)
		{
			return new RlPatchState(RlProduce.CALQUAT, RlCropState.GROWING, RlProduce.CALQUAT.getStages() - 1);
		}
		if (value >= 35 && value <= 255)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		return null;
	}

	private static RlPatchState hops(int value)
	{
		if (value >= 0 && value <= 3)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3 - value);
		}
		if (value >= 4 && value <= 7)
		{
			return new RlPatchState(RlProduce.HAMMERSTONE, RlCropState.GROWING, value - 4);
		}
		if (value >= 8 && value <= 10)
		{
			return new RlPatchState(RlProduce.HAMMERSTONE, RlCropState.HARVESTABLE, 10 - value);
		}
		if (value >= 11 && value <= 13)
		{
			return new RlPatchState(RlProduce.HAMMERSTONE, RlCropState.DISEASED, value - 10);
		}
		if (value >= 14 && value <= 18)
		{
			return new RlPatchState(RlProduce.ASGARNIAN, RlCropState.GROWING, value - 14);
		}
		if (value >= 19 && value <= 21)
		{
			return new RlPatchState(RlProduce.ASGARNIAN, RlCropState.HARVESTABLE, 21 - value);
		}
		if (value >= 22 && value <= 25)
		{
			return new RlPatchState(RlProduce.ASGARNIAN, RlCropState.DISEASED, value - 21);
		}
		if (value >= 26 && value <= 31)
		{
			return new RlPatchState(RlProduce.YANILLIAN, RlCropState.GROWING, value - 26);
		}
		if (value >= 32 && value <= 34)
		{
			return new RlPatchState(RlProduce.YANILLIAN, RlCropState.HARVESTABLE, 34 - value);
		}
		if (value >= 35 && value <= 39)
		{
			return new RlPatchState(RlProduce.YANILLIAN, RlCropState.DISEASED, value - 34);
		}
		if (value >= 40 && value <= 46)
		{
			return new RlPatchState(RlProduce.KRANDORIAN, RlCropState.GROWING, value - 40);
		}
		if (value >= 47 && value <= 49)
		{
			return new RlPatchState(RlProduce.KRANDORIAN, RlCropState.HARVESTABLE, 49 - value);
		}
		if (value >= 50 && value <= 55)
		{
			return new RlPatchState(RlProduce.KRANDORIAN, RlCropState.DISEASED, value - 49);
		}
		if (value >= 56 && value <= 63)
		{
			return new RlPatchState(RlProduce.WILDBLOOD, RlCropState.GROWING, value - 56);
		}
		if (value >= 64 && value <= 66)
		{
			return new RlPatchState(RlProduce.WILDBLOOD, RlCropState.HARVESTABLE, 66 - value);
		}
		if (value >= 67 && value <= 73)
		{
			return new RlPatchState(RlProduce.WILDBLOOD, RlCropState.DISEASED, value - 66);
		}
		if (value >= 74 && value <= 77)
		{
			return new RlPatchState(RlProduce.BARLEY, RlCropState.GROWING, value - 74);
		}
		if (value >= 78 && value <= 80)
		{
			return new RlPatchState(RlProduce.BARLEY, RlCropState.HARVESTABLE, 80 - value);
		}
		if (value >= 81 && value <= 83)
		{
			return new RlPatchState(RlProduce.BARLEY, RlCropState.DISEASED, value - 80);
		}
		if (value >= 84 && value <= 88)
		{
			return new RlPatchState(RlProduce.JUTE, RlCropState.GROWING, value - 84);
		}
		if (value >= 89 && value <= 91)
		{
			return new RlPatchState(RlProduce.JUTE, RlCropState.HARVESTABLE, 91 - value);
		}
		if (value >= 92 && value <= 95)
		{
			return new RlPatchState(RlProduce.JUTE, RlCropState.DISEASED, value - 91);
		}
		if (value >= 96 && value <= 98)
		{
			return new RlPatchState(RlProduce.FLAX, RlCropState.GROWING, value - 96);
		}
		if (value >= 99 && value <= 101)
		{
			return new RlPatchState(RlProduce.FLAX, RlCropState.HARVESTABLE, 101 - value);
		}
		if (value >= 102 && value <= 103)
		{
			return new RlPatchState(RlProduce.FLAX, RlCropState.DISEASED, value - 101);
		}
		if (value >= 104 && value <= 107)
		{
			return new RlPatchState(RlProduce.HEMP, RlCropState.GROWING, value - 104);
		}
		if (value >= 108 && value <= 110)
		{
			return new RlPatchState(RlProduce.HEMP, RlCropState.HARVESTABLE, 110 - value);
		}
		if (value >= 111 && value <= 113)
		{
			return new RlPatchState(RlProduce.HEMP, RlCropState.DISEASED, value - 110);
		}
		if (value >= 114 && value <= 118)
		{
			return new RlPatchState(RlProduce.COTTON, RlCropState.GROWING, value - 114);
		}
		if (value >= 119 && value <= 121)
		{
			return new RlPatchState(RlProduce.COTTON, RlCropState.HARVESTABLE, 121 - value);
		}
		if (value >= 122 && value <= 125)
		{
			return new RlPatchState(RlProduce.COTTON, RlCropState.DISEASED, value - 121);
		}
		if (value >= 126 && value <= 131)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 132 && value <= 135)
		{
			return new RlPatchState(RlProduce.HAMMERSTONE, RlCropState.GROWING, value - 132);
		}
		if (value >= 136 && value <= 138)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 139 && value <= 141)
		{
			return new RlPatchState(RlProduce.HAMMERSTONE, RlCropState.DEAD, value - 138);
		}
		if (value >= 142 && value <= 146)
		{
			return new RlPatchState(RlProduce.ASGARNIAN, RlCropState.GROWING, value - 142);
		}
		if (value >= 147 && value <= 149)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 150 && value <= 153)
		{
			return new RlPatchState(RlProduce.ASGARNIAN, RlCropState.DEAD, value - 149);
		}
		if (value >= 154 && value <= 159)
		{
			return new RlPatchState(RlProduce.YANILLIAN, RlCropState.GROWING, value - 154);
		}
		if (value >= 160 && value <= 162)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 163 && value <= 167)
		{
			return new RlPatchState(RlProduce.YANILLIAN, RlCropState.DEAD, value - 162);
		}
		if (value >= 168 && value <= 174)
		{
			return new RlPatchState(RlProduce.KRANDORIAN, RlCropState.GROWING, value - 168);
		}
		if (value >= 175 && value <= 177)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 178 && value <= 183)
		{
			return new RlPatchState(RlProduce.KRANDORIAN, RlCropState.DEAD, value - 177);
		}
		if (value >= 184 && value <= 191)
		{
			return new RlPatchState(RlProduce.WILDBLOOD, RlCropState.GROWING, value - 184);
		}
		if (value >= 192 && value <= 194)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 195 && value <= 201)
		{
			return new RlPatchState(RlProduce.WILDBLOOD, RlCropState.DEAD, value - 194);
		}
		if (value >= 202 && value <= 205)
		{
			return new RlPatchState(RlProduce.BARLEY, RlCropState.GROWING, value - 202);
		}
		if (value >= 206 && value <= 208)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 209 && value <= 211)
		{
			return new RlPatchState(RlProduce.BARLEY, RlCropState.DEAD, value - 208);
		}
		if (value >= 212 && value <= 216)
		{
			return new RlPatchState(RlProduce.JUTE, RlCropState.GROWING, value - 212);
		}
		if (value >= 217 && value <= 219)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 220 && value <= 223)
		{
			return new RlPatchState(RlProduce.JUTE, RlCropState.DEAD, value - 219);
		}
		if (value >= 224 && value <= 226)
		{
			return new RlPatchState(RlProduce.FLAX, RlCropState.GROWING, value - 224);
		}
		if (value >= 227 && value <= 229)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 230 && value <= 231)
		{
			return new RlPatchState(RlProduce.FLAX, RlCropState.DEAD, value - 229);
		}
		if (value >= 232 && value <= 235)
		{
			return new RlPatchState(RlProduce.HEMP, RlCropState.GROWING, value - 232);
		}
		if (value >= 236 && value <= 238)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 239 && value <= 240)
		{
			return new RlPatchState(RlProduce.HEMP, RlCropState.DEAD, value - 238);
		}
		if (value == 241)
		{
			return new RlPatchState(RlProduce.HEMP, RlCropState.DEAD, 3);
		}
		if (value >= 242 && value <= 246)
		{
			return new RlPatchState(RlProduce.COTTON, RlCropState.GROWING, value - 242);
		}
		if (value >= 247 && value <= 249)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		if (value >= 250 && value <= 253)
		{
			return new RlPatchState(RlProduce.COTTON, RlCropState.DEAD, value - 249);
		}
		if (value >= 254 && value <= 255)
		{
			return new RlPatchState(RlProduce.WEEDS, RlCropState.GROWING, 3);
		}
		return null;
	}
}
