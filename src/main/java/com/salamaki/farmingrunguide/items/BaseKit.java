package com.salamaki.farmingrunguide.items;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lombok.Value;

/** The items taken on every run: worn, and the first inventory row. */
@Value
public class BaseKit
{
	List<Integer> worn;
	List<Integer> inventory;

	public static BaseKit empty()
	{
		return new BaseKit(List.of(), List.of());
	}

	/** "worn ids|inventory ids", each comma-separated. */
	public String encode()
	{
		return join(worn) + "|" + join(inventory);
	}

	public static BaseKit decode(String value)
	{
		if (value == null)
		{
			return empty();
		}
		String[] parts = value.split("\\|", -1);
		if (parts.length != 2)
		{
			return empty();
		}
		try
		{
			return new BaseKit(parse(parts[0]), parse(parts[1]));
		}
		catch (NumberFormatException e)
		{
			return empty();
		}
	}

	private static String join(List<Integer> ids)
	{
		return ids.stream().map(String::valueOf).collect(Collectors.joining(","));
	}

	private static List<Integer> parse(String s)
	{
		List<Integer> ids = new ArrayList<>();
		if (!s.isEmpty())
		{
			for (String part : s.split(","))
			{
				ids.add(Integer.parseInt(part.trim()));
			}
		}
		return List.copyOf(ids);
	}
}
