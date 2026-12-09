package com.sazzeb.tavelwisemobile.trips.builder

internal data class FilterSection(val title: String, val options: List<String>)

internal enum class TripFilter(val description: String, val sections: List<FilterSection>) {
    ACCOMMODATION(
        "Choose stay types first, then set the practical requirements.",
        listOf(
            FilterSection("Stay type", listOf(
                "Hotel", "Boutique hotel", "Resort", "Apartment", "Serviced apartment",
                "Vacation rental", "Hostel", "Guesthouse", "Bed & breakfast", "Homestay",
                "Cabin", "Villa", "Farm stay", "Campsite", "Glamping",
                "RV site", "All-inclusive resort",
            )),
            FilterSection("Room & facilities", listOf(
                "Private room", "Entire place", "Dorm bed", "Kitchen", "Breakfast",
                "Wi-Fi", "Pool", "Laundry", "Parking", "Workspace",
                "Family rooms",
            )),
            FilterSection("Requirements", listOf(
                "Step-free room", "Pet friendly", "Free cancellation", "Pay at property", "Near transit",
                "Rating 4+", "Include fees", "Unknown price OK",
            )),
        )
    ),
    TRANSPORTATION(
        "Set long-distance and local travel preferences independently.",
        listOf(
            FilterSection("Getting to the destination", listOf(
                "Flight", "Train", "Bus or coach", "Drive", "Ferry",
                "Cruise", "Multimodal",
            )),
            FilterSection("Getting around", listOf(
                "Walk", "Bike", "Public transit", "Rideshare", "Taxi",
                "Rental car", "Airport shuttle", "Private transfer", "Ferry",
            )),
            FilterSection("Route limits", listOf(
                "Direct only", "1 connection max", "Flexible airports", "Avoid overnight routes", "Max travel time",
                "Max walking distance", "Accessible transfer", "Luggage included",
            )),
            FilterSection("Trip model", listOf(
                "Round trip", "One way", "Multi-city", "Open jaw",
            )),
        )
    ),
    ACTIVITY_TIMES(
        "Set preferred activity hours in the destination’s local time.",
        listOf(
            FilterSection("Suggested windows", listOf(
                "Any time", "Early morning · 06–09", "Morning · 09–12", "Afternoon · 12–17", "Evening · 17–21",
                "Late night · 21–02", "Custom hours",
            )),
            FilterSection("Duration & buffer", listOf(
                "Under 1 hour", "1–2 hours", "Half day", "Full day", "30-min buffer",
                "Avoid back-to-back",
            )),
            FilterSection("Availability rules", listOf(
                "Weekdays", "Weekends", "Open during my window", "Show unknown hours", "Hide unknown hours",
            )),
        )
    ),
    SHOPPING(
        "Find the places you want to browse and decide how much to spend.",
        listOf(
            FilterSection("Store or market", listOf(
                "Local markets", "Farmers markets", "Flea markets", "Vintage & thrift", "Independent boutiques",
                "Department stores", "Malls", "Outlets", "Duty free", "Night markets",
            )),
            FilterSection("What to buy", listOf(
                "Crafts & ceramics", "Souvenirs", "Fashion", "Books & records", "Local food",
                "Jewelry", "Antiques", "Outdoor gear",
            )),
            FilterSection("Visit preferences", listOf(
                "Open on trip dates", "Open during my hours", "Walkable", "Step-free entrance", "Locally made",
                "Tax-free shopping", "Indoor",
            )),
            FilterSection("Purchase budget", listOf(
                "No cap", "Under \$25", "Under \$50", "Under \$100", "Custom amount",
            )),
        )
    ),
    CULTURE_HISTORY(
        "Filter for the stories, collections, and traditions you want to explore.",
        listOf(
            FilterSection("Site or experience", listOf(
                "UNESCO heritage", "Museums", "Art galleries", "Historic districts", "Architecture",
                "Monuments", "Archaeology", "Religious sites", "Living traditions", "Performing arts",
                "Memorials", "Local festivals", "Cultural workshops",
            )),
            FilterSection("How to visit", listOf(
                "Self-guided", "Local guide", "Audio guide", "Small group", "Private tour",
                "Family friendly", "Language options",
            )),
            FilterSection("Access & ticketing", listOf(
                "Free entry", "Timed entry", "Skip the line", "Step-free route", "Quiet hours",
                "Allow unverified hours",
            )),
        )
    ),
    ACTIVITIES_RECREATION(
        "Pick the activities you enjoy and how active you want the trip to be.",
        listOf(
            FilterSection("Outdoor activities", listOf(
                "Hiking", "Cycling", "Kayaking", "Snorkeling", "Diving",
                "Surfing", "Skiing", "Climbing", "Wildlife viewing", "Gardens",
                "Beaches", "Boat tours", "Scenic drives",
            )),
            FilterSection("Indoor & social", listOf(
                "Classes & workshops", "Escape rooms", "Theme parks", "Games & arcades", "Spas",
                "Photography", "Family attractions", "Sports venues",
            )),
            FilterSection("Effort, equipment & access", listOf(
                "Easy", "Moderate", "Challenging", "Equipment included", "Beginner friendly",
                "Group activity", "Solo friendly", "Step-free",
            )),
            FilterSection("Typical duration", listOf(
                "Under 1 hour", "1–2 hours", "Half day", "Full day", "Multi-day",
            )),
        )
    ),
    FOOD_DRINK(
        "Look for local favorites, dietary fit, and the kind of meal you want.",
        listOf(
            FilterSection("Food experiences", listOf(
                "Local cuisine", "Street food", "Food tours", "Cafés", "Bakeries",
                "Pubs", "Fine dining", "Cooking classes", "Farmers markets", "Tea & coffee",
                "Vineyards",
            )),
            FilterSection("Dietary needs", listOf(
                "Vegetarian", "Vegan", "Halal", "Kosher", "Gluten-free",
                "Allergy information", "Alcohol-free",
            )),
            FilterSection("Meal & access", listOf(
                "Breakfast", "Lunch", "Dinner", "Late-night", "Takeout",
                "Reservations", "Outdoor seats", "Step-free",
            )),
        )
    ),
    EVENTS_NIGHTLIFE(
        "Search events with known dates and manage uncertain times separately.",
        listOf(
            FilterSection("Event type", listOf(
                "Concerts", "Festivals", "Theatre", "Comedy", "Sports",
                "Exhibitions", "Conferences", "Conventions", "Community events", "Nightclubs",
                "Live music", "Family shows",
            )),
            FilterSection("Practical filters", listOf(
                "In my trip window", "Known start time", "Free admission", "Accessible seating", "Age restrictions",
                "Indoor", "Outdoor", "Ticketed",
            )),
            FilterSection("Time preferences", listOf(
                "Matinee", "Evening", "Late night", "Include unverified times",
            )),
        )
    ),
    NATURE_OUTDOORS(
        "Balance landscapes, climate and an indoor alternative.",
        listOf(
            FilterSection("Landscape", listOf(
                "National parks", "Beaches", "Mountains", "Lakes", "Forests",
                "Desert", "Waterfalls", "Nature reserves", "Botanical gardens", "Coastal walks",
            )),
            FilterSection("Experience", listOf(
                "Wildlife", "Birdwatching", "Stargazing", "Photography", "Picnic",
                "Gardens", "Scenic rail",
            )),
            FilterSection("Weather comfort", listOf(
                "Warm", "Mild", "Cool", "Snow okay", "Avoid heavy rain",
                "Avoid heat", "Indoor fallback",
            )),
        )
    ),
    WELLNESS_RELAXATION(
        "Find slower activities and low-stimulation places.",
        listOf(
            FilterSection("Experiences", listOf(
                "Spas", "Thermal baths", "Yoga", "Meditation", "Wellness retreat",
                "Swimming", "Quiet gardens", "Beach time",
            )),
            FilterSection("Environment", listOf(
                "Quiet hours", "Adults-only", "Private access", "Small groups", "Indoor backup",
                "Step-free route",
            )),
        )
    ),
    ACCESSIBILITY(
        "Choose the details that matter. Missing fields always show as unverified.",
        listOf(
            FilterSection("Movement & facilities", listOf(
                "Step-free entrance", "Wheelchair-accessible route", "Accessible toilet", "Elevator", "Accessible parking",
                "Transfer assistance", "Accessible room",
            )),
            FilterSection("Sensory & communication", listOf(
                "Quiet hours", "Low-stimulation spaces", "Audio description", "Captions", "Sign-language support",
                "Service animals", "Verified language support",
            )),
            FilterSection("Evidence", listOf(
                "Verified details only", "Show unverified separately", "Ask provider", "Save as must-have",
            )),
        )
    ),
    PRACTICAL_NEEDS(
        "Narrow results for what matters to your travel party.",
        listOf(
            FilterSection("Traveling with", listOf(
                "Children", "Infants", "Older travelers", "Pets", "Group of friends",
                "Work travel",
            )),
            FilterSection("Practical preferences", listOf(
                "Near medical services", "Public restrooms", "Luggage storage", "Reliable Wi-Fi", "Remote-work space",
                "Low walking distance", "Free cancellation", "Pay at arrival",
            )),
            FilterSection("Search visibility", listOf(
                "Show free places", "Show verified hours", "Keep indoor alternatives", "Prefer less crowded places",
            )),
        )
    ),
    TRIP_STYLE(
        "Borrow a starting point and customize the rest.",
        listOf(
            FilterSection("Travel style", listOf(
                "City break", "Beach escape", "Road trip", "Nature getaway", "Culture trip",
                "Food trip", "Shopping break", "Wellness", "Adventure", "Family holiday",
                "Honeymoon", "Work & leisure", "Multi-city",
            )),
            FilterSection("Pace", listOf(
                "Relaxed", "Balanced", "Packed",
            )),
            FilterSection("Preferences", listOf(
                "Hidden gems", "Popular sights", "Less walking", "More downtime", "Guided",
                "Independent",
            )),
        )
    ),
    SEARCH_RULES(
        "Use requirements to exclude results and preferences to rank them.",
        listOf(
            FilterSection("Must have", listOf(
                "Within total trip budget", "Verified accessibility", "Open during my window",
            )),
            FilterSection("Preferred", listOf(
                "Markets", "Culture", "Morning activities",
            )),
            FilterSection("Exclude", listOf(
                "Overnight transport", "Strenuous activities",
            )),
            FilterSection("If a field is missing", listOf(
                "Show as needs review", "Hide for strict filters",
            )),
        )
    ),
}
