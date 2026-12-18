package com.salamaki.farmrunplanner.model;

import lombok.Value;

@Value
public class Requirement
{
	RequirementKind kind;
	String key;
	int amount;
}
