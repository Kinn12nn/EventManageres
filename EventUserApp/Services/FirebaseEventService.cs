using EventUserApp.Models;
using Firebase.Database;
using System.Collections.Generic;
using System.Linq;
using System.Threading.Tasks;

namespace EventUserApp.Services
{
    public class FirebaseEventService
    {
        // Dán URL Firebase Realtime Database của dự án EventManagerCloud vào đây
        private const string FirebaseUrl = "https://eventmanageradmin-ea522-default-rtdb.asia-southeast1.firebasedatabase.app/";
        private readonly FirebaseClient _firebaseClient;

        public FirebaseEventService()
        {
            _firebaseClient = new FirebaseClient(FirebaseUrl);
        }

        public async Task<List<EventItem>> GetEventsFromCloudAsync()
        {
            var firebaseEvents = await _firebaseClient
                .Child("events")
                .OnceAsync<EventItem>();

            return firebaseEvents
                .Where(item => item.Object != null)
                .Select(item => item.Object)
                .ToList();
        }
    }
}