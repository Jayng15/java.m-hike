using Microsoft.Extensions.Logging;

namespace M_Hike;

public static class MauiProgram
{
	public static MauiApp CreateMauiApp()
	{
		var builder = MauiApp.CreateBuilder();
		builder
			.UseMauiApp<App>()
			.ConfigureFonts(fonts =>
			{
				fonts.AddFont("OpenSans-Regular.ttf", "OpenSansRegular");
				fonts.AddFont("OpenSans-Semibold.ttf", "OpenSansSemibold");
			});

		var dbPath = System.IO.Path.Combine(FileSystem.AppDataDirectory, "mhike.db3");
		builder.Services.AddSingleton(new Database.DatabaseService(dbPath));
		builder.Services.AddSingleton<Database.HikeRepository>();

#if DEBUG
		builder.Logging.AddDebug();
#endif

		return builder.Build();
	}
}
