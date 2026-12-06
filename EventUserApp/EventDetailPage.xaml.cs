using EventUserApp.Models;
using EventUserApp.Services;
using System;

namespace EventUserApp
{
    public partial class EventDetailPage : ContentPage
    {
        private readonly EventItem _event;
        private readonly FavouriteDatabase _favDb;

        public EventDetailPage(EventItem selectedEvent, FavouriteDatabase favDb)
        {
            InitializeComponent();
            _event = selectedEvent;
            _favDb = favDb;

            LblEventName.Text = _event.eventName;
            LblDate.Text = $"📅 Date: {_event.eventDate}";
            LblLocation.Text = $"📍 Location: {_event.location}";
            LblOrganizer.Text = $"🏢 Organizer: {_event.organizer}";

            string email = string.IsNullOrWhiteSpace(_event.contactEmail) ? "N/A" : _event.contactEmail;
            string phone = string.IsNullOrWhiteSpace(_event.contactPhone) ? "N/A" : _event.contactPhone;
            LblContact.Text = $"✉️ {email}  |  📞 {phone}";

            LblDescription.Text = string.IsNullOrWhiteSpace(_event.description)
                ? "No description provided."
                : _event.description;

            BtnDetailFavourite.Text = _event.FavouriteIcon;
            SessionsCollectionView.ItemsSource = _event.sessions;
        }

        private async void OnDetailFavouriteClicked(object sender, EventArgs e)
        {
            _event.IsFavourite = !_event.IsFavourite;
            BtnDetailFavourite.Text = _event.FavouriteIcon;
            await _favDb.ToggleFavouriteAsync(_event.eventId, _event.IsFavourite);
        }
    }
}