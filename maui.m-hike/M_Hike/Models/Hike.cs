namespace M_Hike.Models;

using SQLite;

public class Hike
{
    [PrimaryKey, AutoIncrement]
    public int Id { get; set; }

    [NotNull]
    public string Name { get; set; } = string.Empty;

    [NotNull]
    public string Location { get; set; } = string.Empty;

    [NotNull]
    public string Date { get; set; } = string.Empty;

    public bool ParkingAvailable { get; set; }

    [NotNull]
    public string Length { get; set; } = string.Empty;

    [NotNull]
    public string Difficulty { get; set; } = "Easy";

    public string? Description { get; set; }

    public string? CustomField1 { get; set; }

    public string? CustomField2 { get; set; }
}
