using System.Collections.Generic;
using System.ComponentModel;
using System.Runtime.CompilerServices;

namespace EventUserApp.Models
{
    public class SessionItem
    {
        public int sessionId { get; set; }
        public int eventId { get; set; }
        public string? sessionName { get; set; }
        public string? sessionTime { get; set; }
        public string? speaker { get; set; }
        public string? room { get; set; }
        public string? sessionType { get; set; }
        public string? description { get; set; }
    }

    public class EventItem : INotifyPropertyChanged
    {
        public int eventId { get; set; }
        public string? eventName { get; set; }
        public string? eventDate { get; set; }
        public string? location { get; set; }
        public string? organizer { get; set; }
        public string? description { get; set; }
        public string? contactEmail { get; set; }
        public string? contactPhone { get; set; }
        public List<SessionItem> sessions { get; set; } = new List<SessionItem>();

        private bool _isFavourite;
        public bool IsFavourite
        {
            get => _isFavourite;
            set
            {
                if (_isFavourite != value)
                {
                    _isFavourite = value;
                    OnPropertyChanged();
                    OnPropertyChanged(nameof(FavouriteIcon));
                }
            }
        }

        public string FavouriteIcon => IsFavourite ? "❤️" : "🤍";
        public int SessionCount => sessions?.Count ?? 0;

        public event PropertyChangedEventHandler? PropertyChanged;
        protected void OnPropertyChanged([CallerMemberName] string? name = null) =>
            PropertyChanged?.Invoke(this, new PropertyChangedEventArgs(name));
    }
}