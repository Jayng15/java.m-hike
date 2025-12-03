using M_Hike.Database;
using M_Hike.Models;

namespace M_Hike.Views;

public partial class HikeDetailsPage : ContentPage
{
    private readonly HikeRepository _repo;
    private readonly int _hikeId;
    private Hike? _hike;

    public HikeDetailsPage(HikeRepository repo, int hikeId)
    {
        InitializeComponent();
        _repo = repo;
        _hikeId = hikeId;
    }

    protected override async void OnAppearing()
    {
        base.OnAppearing();
        _hike = await _repo.GetHikeAsync(_hikeId);
        if (_hike == null)
        {
            await DisplayAlert("Error", "Hike not found", "OK");
            await Navigation.PopAsync();
            return;
        }
        BindData();
    }

    private void BindData()
    {
        NameLabel.Text = _hike!.Name;
        LocationLabel.Text = $"Location: {_hike.Location}";
        DateLabel.Text = $"Date: {_hike.Date}";
        LengthLabel.Text = $"Length: {_hike.Length}";
        DifficultyLabel.Text = $"Difficulty: {_hike.Difficulty}";
        ParkingLabel.Text = $"Parking: {(_hike.ParkingAvailable ? "Yes" : "No")}";
        DescriptionLabel.Text = $"Description: {_hike.Description}";
        Custom1Label.Text = $"Trail condition: {_hike.CustomField1}";
        Custom2Label.Text = $"Gear/notes: {_hike.CustomField2}";
    }

    private async void OnDeleteClicked(object sender, EventArgs e)
    {
        if (_hike == null) return;
        var confirm = await DisplayAlert("Delete", "Delete this hike?", "Delete", "Cancel");
        if (!confirm) return;
        await _repo.DeleteHikeAsync(_hike);
        await Navigation.PopAsync();
    }
}
