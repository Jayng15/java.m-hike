using M_Hike.Database;
using M_Hike.Models;
using M_Hike.Services;

namespace M_Hike.Views;

public partial class AddHikePage : ContentPage
{
    private readonly HikeRepository _repo;

    public AddHikePage(HikeRepository repo)
    {
        InitializeComponent();
        _repo = repo;
        DifficultyPicker.SelectedIndex = 0;
        LoadIfEditing();
    }

    private void LoadIfEditing()
    {
        if (BindingContext is Hike hike)
        {
            NameEntry.Text = hike.Name;
            LocationEntry.Text = hike.Location;
            DateEntry.Text = hike.Date;
            LengthEntry.Text = hike.Length;
            ParkingSwitch.IsToggled = hike.ParkingAvailable;
            DifficultyPicker.SelectedItem = hike.Difficulty;
            DescriptionEditor.Text = hike.Description;
            Custom1Editor.Text = hike.CustomField1;
            Custom2Editor.Text = hike.CustomField2;
        }
    }

    private async void OnSaveClicked(object sender, EventArgs e)
    {
        var hike = BindingContext as Hike ?? new Hike
        {
            Name = NameEntry.Text?.Trim() ?? string.Empty,
            Location = LocationEntry.Text?.Trim() ?? string.Empty,
            Date = DateEntry.Text?.Trim() ?? string.Empty,
            Length = LengthEntry.Text?.Trim() ?? string.Empty,
            Difficulty = DifficultyPicker.SelectedItem?.ToString() ?? "Easy",
            ParkingAvailable = ParkingSwitch.IsToggled,
            Description = DescriptionEditor.Text?.Trim(),
            CustomField1 = Custom1Editor.Text?.Trim(),
            CustomField2 = Custom2Editor.Text?.Trim()
        };

        var validation = ValidationService.ValidateHike(hike);
        if (!validation.IsValid)
        {
            await DisplayAlert("Validation", validation.Message, "OK");
            return;
        }

        await _repo.SaveHikeAsync(hike);
        await Shell.Current.GoToAsync("..", true);
    }
}
