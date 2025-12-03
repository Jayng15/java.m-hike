namespace M_Hike;

using Microsoft.Extensions.DependencyInjection;
using M_Hike.Database;
using M_Hike.Views;

public partial class App : Application
{
	public App()
	{
		InitializeComponent();

		var repo = Current.Services.GetRequiredService<HikeRepository>();
		var db = Current.Services.GetRequiredService<DatabaseService>();
		// Fire-and-forget init
		_ = db.InitializeAsync();
		MainPage = new NavigationPage(new HikeListPage(repo));
	}
}
