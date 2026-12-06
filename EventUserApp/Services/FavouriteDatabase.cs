using SQLite;
using System.Collections.Generic;
using System.IO;
using System.Linq;
using System.Threading.Tasks;

namespace EventUserApp.Services
{
    public class FavouriteRecord
    {
        [PrimaryKey]
        public int EventId { get; set; }
    }

    public class FavouriteDatabase
    {
        private readonly SQLiteAsyncConnection _database;

        public FavouriteDatabase()
        {
            string dbPath = Path.Combine(FileSystem.AppDataDirectory, "UserFavourites.db3");
            _database = new SQLiteAsyncConnection(dbPath);
            _database.CreateTableAsync<FavouriteRecord>().Wait();
        }

        public async Task<HashSet<int>> GetFavouriteIdsAsync()
        {
            var list = await _database.Table<FavouriteRecord>().ToListAsync();
            return list.Select(x => x.EventId).ToHashSet();
        }

        public async Task ToggleFavouriteAsync(int eventId, bool isFavourite)
        {
            if (isFavourite)
                await _database.InsertOrReplaceAsync(new FavouriteRecord { EventId = eventId });
            else
                await _database.DeleteAsync<FavouriteRecord>(eventId);
        }
    }
}