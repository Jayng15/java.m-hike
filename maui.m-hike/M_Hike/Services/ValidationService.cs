namespace M_Hike.Services;

using M_Hike.Models;

public static class ValidationService
{
    public static (bool IsValid, string Message) ValidateHike(Hike hike)
    {
        if (string.IsNullOrWhiteSpace(hike.Name))
            return (false, "Name is required");
        if (string.IsNullOrWhiteSpace(hike.Location))
            return (false, "Location is required");
        if (string.IsNullOrWhiteSpace(hike.Date))
            return (false, "Date is required");
        if (string.IsNullOrWhiteSpace(hike.Length))
            return (false, "Length is required");
        if (string.IsNullOrWhiteSpace(hike.Difficulty))
            return (false, "Difficulty is required");
        return (true, string.Empty);
    }
}
