using M_Hike.Database;
using M_Hike.Models;

namespace M_Hike.Views;

public partial class HikeListPage : ContentPage
{
    private readonly HikeRepository _repo;

    public HikeListPage(HikeRepository repo)
    {
        InitializeComponent();
        _repo = repo;
    }

    protected override async void OnAppearing()
    {
        base.OnAppearing();
        await LoadData();
    }

    private async Task LoadData()
    {
        var items = await _repo.GetHikesAsync();
        HikeList.ItemsSource = items;
        EmptyLabel.IsVisible = items.Count == 0;
    }

    private async void OnAddClicked(object sender, EventArgs e)
    {
        await Navigation.PushAsync(new AddHikePage(_repo));
    }

    private async void OnSelectionChanged(object sender, SelectionChangedEventArgs e)
    {
        if (e.CurrentSelection.FirstOrDefault() is Hike hike)
        {
            await Navigation.PushAsync(new HikeDetailsPage(_repo, hike.Id));
            HikeList.SelectedItem = null;
        }
    }
}
