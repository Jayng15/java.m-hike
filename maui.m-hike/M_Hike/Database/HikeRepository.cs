namespace M_Hike.Database;

using M_Hike.Models;

public class HikeRepository
{
    private readonly DatabaseService _db;

    public HikeRepository(DatabaseService db)
    {
        _db = db;
    }

    public Task<List<Hike>> GetHikesAsync() =>
        _db.Connection.Table<Hike>().OrderByDescending(h => h.Date).ToListAsync();

    public Task<Hike?> GetHikeAsync(int id) =>
        _db.Connection.Table<Hike>().FirstOrDefaultAsync(h => h.Id == id);

    public Task<int> SaveHikeAsync(Hike hike)
    {
        if (hike.Id != 0)
            return _db.Connection.UpdateAsync(hike);
        return _db.Connection.InsertAsync(hike);
    }

    public Task<int> DeleteHikeAsync(Hike hike) =>
        _db.Connection.DeleteAsync(hike);
}
