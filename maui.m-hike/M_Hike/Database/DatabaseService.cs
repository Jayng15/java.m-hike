namespace M_Hike.Database;

using SQLite;
using M_Hike.Models;

public class DatabaseService
{
    private readonly SQLiteAsyncConnection _connection;

    public DatabaseService(string dbPath)
    {
        _connection = new SQLiteAsyncConnection(dbPath);
    }

    public Task InitializeAsync()
    {
        return _connection.CreateTableAsync<Hike>();
    }

    public SQLiteAsyncConnection Connection => _connection;
}
