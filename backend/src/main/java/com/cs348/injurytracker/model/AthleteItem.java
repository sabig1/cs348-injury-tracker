package com.cs348.injurytracker.model;

// sportId is here so the form can filter athletes by sport without another query
public record AthleteItem(int id, String label, int teamId, int sportId, String position) {
}
