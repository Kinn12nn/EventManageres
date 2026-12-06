using EventUserApp.Models;
using EventUserApp.Services;
using System;
using System.Collections.Generic;
using System.Collections.ObjectModel;
using System.Linq;
using System.Threading.Tasks;

namespace EventUserApp
{
    public partial class MainPage : ContentPage
    {
        private readonly FirebaseEventService _firebaseService;
        private readonly FavouriteDatabase _favDb;

        private List<EventItem> _allEvents = new List<EventItem>();
        public ObservableCollection<EventItem> DisplayedEvents { get; set; } = new ObservableCollection<EventItem>();
        private bool _showOnlyFavourites = false;

        public MainPage()
        {
            InitializeComponent();
            _firebaseService = new FirebaseEventService();
            _favDb = new FavouriteDatabase();
            EventsCollectionView.ItemsSource = DisplayedEvents;
        }

        protected override async void OnAppearing()
        {
            base.OnAppearing();
            await LoadEventsAsync();
        }

        private async Task LoadEventsAsync()
        {
            try
            {
                EventsRefreshView.IsRefreshing = true;
                var cloudEvents = await _firebaseService.GetEventsFromCloudAsync();
                var favIds = await _favDb.GetFavouriteIdsAsync();

                foreach (var ev in cloudEvents)
                {
                    ev.IsFavourite = favIds.Contains(ev.eventId);
                }

                _allEvents = cloudEvents;
                ApplyFilters();
            }
            catch (Exception ex)
            {
                await DisplayAlert("Connection Error", "Unable to load events from Cloud: " + ex.Message, "OK");
            }
            finally
            {
                EventsRefreshView.IsRefreshing = false;
            }
        }

        private void ApplyFilters()
        {
            string keyword = EventSearchBar.Text?.Trim().ToLower() ?? "";
            IEnumerable<EventItem> filtered = _allEvents;

            if (_showOnlyFavourites)
            {
                filtered = filtered.Where(e => e.IsFavourite);
            }

            if (!string.IsNullOrEmpty(keyword))
            {
                filtered = filtered.Where(e =>
                    (!string.IsNullOrEmpty(e.eventName) && e.eventName.ToLower().Contains(keyword)) ||
                    (!string.IsNullOrEmpty(e.eventDate) && e.eventDate.ToLower().Contains(keyword)));
            }

            DisplayedEvents.Clear();
            foreach (var item in filtered)
            {
                DisplayedEvents.Add(item);
            }
        }

        private void OnSearchTextChanged(object sender, TextChangedEventArgs e) => ApplyFilters();

        private void OnFilterAllClicked(object sender, EventArgs e)
        {
            _showOnlyFavourites = false;
            BtnAllEvents.BackgroundColor = Color.FromArgb("#1565C0");
            BtnAllEvents.TextColor = Colors.White;
            BtnFavourites.BackgroundColor = Color.FromArgb("#E0E0E0");
            BtnFavourites.TextColor = Color.FromArgb("#212121");
            ApplyFilters();
        }

        private void OnFilterFavouritesClicked(object sender, EventArgs e)
        {
            _showOnlyFavourites = true;
            BtnFavourites.BackgroundColor = Color.FromArgb("#D32F2F");
            BtnFavourites.TextColor = Colors.White;
            BtnAllEvents.BackgroundColor = Color.FromArgb("#E0E0E0");
            BtnAllEvents.TextColor = Color.FromArgb("#212121");
            ApplyFilters();
        }

        private async void OnToggleFavouriteClicked(object sender, EventArgs e)
        {
            if (sender is Button btn && btn.CommandParameter is EventItem selectedEvent)
            {
                selectedEvent.IsFavourite = !selectedEvent.IsFavourite;
                await _favDb.ToggleFavouriteAsync(selectedEvent.eventId, selectedEvent.IsFavourite);
                if (_showOnlyFavourites && !selectedEvent.IsFavourite)
                {
                    DisplayedEvents.Remove(selectedEvent);
                }
            }
        }

        private async void OnEventSelected(object sender, SelectionChangedEventArgs e)
        {
            if (e.CurrentSelection.FirstOrDefault() is EventItem selectedEvent)
            {
                EventsCollectionView.SelectedItem = null;
                await Navigation.PushAsync(new EventDetailPage(selectedEvent, _favDb));
            }
        }

        private async void OnRefreshClicked(object sender, EventArgs e) => await LoadEventsAsync();
        private async void OnPullToRefresh(object sender, EventArgs e) => await LoadEventsAsync();
    }
}