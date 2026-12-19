package com.example.data

data class SpeakingSituation(
    val id: String,
    val category: String,
    val categoryLabel: String,
    val title: String,
    val scenario: String,
    val role: String,
    val objective: String
)

/**
 * All 50 curated speaking situations ported directly from FreeLingo's `backend/app/data/situations.py`.
 */
object SituationsCatalog {
    val CATEGORIES = listOf(
        "all" to "All",
        "daily_life" to "Daily Life",
        "travel" to "Travel",
        "shopping_services" to "Shopping",
        "social" to "Social",
        "work" to "Work"
    )

    val ALL: List<SpeakingSituation> = listOf(
        // Daily life (10)
        SpeakingSituation("medical_appointment", "daily_life", "Daily Life", "Booking a medical appointment", "Call a medical practice to arrange a routine appointment.", "Receptionist", "Briefly explain the reason, clarify availability and confirm details."),
        SpeakingSituation("neighbour_problem", "daily_life", "Daily Life", "A problem with a neighbour", "Speak to a neighbour about repeated evening noise.", "Neighbour", "Explain politely, hear their perspective and agree on a compromise."),
        SpeakingSituation("flat_viewing", "daily_life", "Daily Life", "Viewing a flat", "Visit a flat you might rent.", "Estate agent", "Ask about the flat, clarify rent and conditions, and express next steps."),
        SpeakingSituation("school_meeting", "daily_life", "Daily Life", "A school meeting", "Attend a meeting about a child's experience at school.", "Teacher", "Ask about progress, explain a concern and agree on follow-up."),
        SpeakingSituation("household_repair", "daily_life", "Daily Life", "Arranging a household repair", "Arrange help for a broken household appliance.", "Repair pro", "Describe the fault, clarify timing and cost, and confirm a visit."),
        SpeakingSituation("recount_day", "daily_life", "Daily Life", "Talking about your day", "Catch up with a friend at the end of an ordinary day.", "Friend", "Describe what you did, share a highlight and respond to your friend."),
        SpeakingSituation("weather_chat", "daily_life", "Daily Life", "Talking about the weather", "Chat with a neighbour about the weather and plans.", "Neighbour", "Describe the weather, say what you like and link it to your plans."),
        SpeakingSituation("daily_routine", "daily_life", "Daily Life", "Talking about your routine", "Talk with an acquaintance about a normal weekday.", "Acquaintance", "Describe usual activities and times, and compare routines."),
        SpeakingSituation("household_chores", "daily_life", "Daily Life", "Sharing household chores", "Decide with a housemate who will do the chores.", "Housemate", "Say what needs doing, split tasks and agree when to do them."),
        SpeakingSituation("plan_dinner", "daily_life", "Daily Life", "Planning dinner", "Decide what to cook with someone you live with.", "Housemate", "Suggest a meal, check ingredients and list what else you need."),

        // Travel (10)
        SpeakingSituation("change_reservation", "travel", "Travel", "Changing a reservation", "Change the date of a travel reservation.", "Reservations agent", "Explain the change, compare alternatives and confirm."),
        SpeakingSituation("hotel_problem", "travel", "Travel", "A problem at the hotel", "Report a problem with your hotel room.", "Receptionist", "Describe the issue, request a solution and confirm."),
        SpeakingSituation("ask_directions", "travel", "Travel", "Asking for directions", "Find a destination in an unfamiliar town.", "Local resident", "Ask clearly, clarify a confusing step and confirm the route."),
        SpeakingSituation("missed_connection", "travel", "Travel", "A missed connection", "A delay caused you to miss a connecting train or flight.", "Transport agent", "Explain the delay, ask alternatives and confirm your next leg."),
        SpeakingSituation("lost_luggage", "travel", "Travel", "Lost luggage", "Your suitcase did not arrive at the destination.", "Baggage agent", "Describe the bag, explain your journey and agree on updates."),
        SpeakingSituation("buy_ticket", "travel", "Travel", "Buying a ticket", "Buy a ticket for a journey at a station.", "Ticket agent", "State your destination, check times and price, and choose a ticket."),
        SpeakingSituation("hotel_check_in", "travel", "Travel", "Checking in at a hotel", "Arrive at a hotel with a confirmed reservation.", "Receptionist", "Confirm your booking and ask about room and breakfast."),
        SpeakingSituation("taxi_ride", "travel", "Travel", "Booking a taxi", "Call to request a local taxi pickup.", "Dispatcher", "Give pickup and destination and confirm arrival time."),
        SpeakingSituation("collect_key", "travel", "Travel", "Collecting a key", "Meet a host to collect an apartment key.", "Host", "Clarify entry instructions and agree on key return."),
        SpeakingSituation("local_recommendations", "travel", "Travel", "Asking what to visit", "Ask a local for relaxed sightseeing ideas.", "Local resident", "Share interests, ask about suggestions and pick a spot."),

        // Shopping & services (10)
        SpeakingSituation("return_purchase", "shopping_services", "Shopping", "Returning a purchase", "Return an item that is faulty or unsuitable.", "Shop assistant", "Explain the reason, clarify policy and agree on refund or exchange."),
        SpeakingSituation("restaurant_order", "shopping_services", "Shopping", "Ordering at a restaurant", "Order a meal with a dietary preference.", "Server", "Choose dishes, clarify an ingredient and confirm your order."),
        SpeakingSituation("phone_contract", "shopping_services", "Shopping", "Choosing a phone contract", "Compare mobile-phone plans in a shop.", "Shop adviser", "Describe usage, clarify price and commitment, and decide."),
        SpeakingSituation("bank_appointment", "shopping_services", "Shopping", "An appointment at the bank", "Ask about opening a basic account.", "Bank clerk", "Explain your need, ask about fees and documents, and plan next step."),
        SpeakingSituation("delivery_problem", "shopping_services", "Shopping", "A delivery problem", "Contact support about a missing or damaged parcel.", "Support rep", "Describe the issue, request a remedy and confirm next steps."),
        SpeakingSituation("bakery_purchase", "shopping_services", "Shopping", "Shopping at a bakery", "Buy bread or breakfast items at a bakery.", "Bakery assistant", "Ask for items and quantities, check price and pay."),
        SpeakingSituation("clothes_shopping", "shopping_services", "Shopping", "Shopping for clothes", "Look for an everyday item of clothing.", "Shop assistant", "Describe what you want, ask about sizes and try it on."),
        SpeakingSituation("cafe_order", "shopping_services", "Shopping", "Ordering at a café", "Order a drink and snack at a café counter.", "Barista", "Pick a drink and snack, choose stay or takeaway, and pay."),
        SpeakingSituation("haircut_appointment", "shopping_services", "Shopping", "Getting a haircut", "Sit at a hairdresser's for a trim.", "Hairdresser", "Explain the cut, clarify length and confirm preferences."),
        SpeakingSituation("supermarket_help", "shopping_services", "Shopping", "Asking for help at a supermarket", "Find everyday groceries in a large shop.", "Staff member", "Ask where items are, clarify which kind and confirm."),

        // Social (10)
        SpeakingSituation("meet_someone", "social", "Social", "Meeting someone new", "Meet another guest at a small gathering.", "Guest", "Introduce yourself, find a shared interest and keep flow."),
        SpeakingSituation("make_plans", "social", "Social", "Making plans", "Arrange an activity with a busy friend.", "Friend", "Suggest an idea, negotiate timing and confirm place."),
        SpeakingSituation("decline_invitation", "social", "Social", "Declining an invitation", "Turn down a friend's invitation politely.", "Friend", "Decline warmly and optionally suggest another time."),
        SpeakingSituation("resolve_misunderstanding", "social", "Social", "Resolving a misunderstanding", "Clear up confusion over shared plans.", "Friend", "Explain intent, acknowledge the mix-up and align on a plan."),
        SpeakingSituation("host_visitors", "social", "Social", "Hosting visitors", "Welcome friends staying over.", "Visiting friend", "Explain arrangements and plan a simple activity."),
        SpeakingSituation("congratulate_friend", "social", "Social", "Congratulating a friend", "Celebrate a friend's birthday or good news.", "Friend", "Congratulate, ask about the occasion and react warmly."),
        SpeakingSituation("hobbies_chat", "social", "Social", "Talking about hobbies", "Chat about free-time interests.", "Friend", "Explain what you enjoy and spot a shared hobby."),
        SpeakingSituation("family_chat", "social", "Social", "Talking about your family", "Friendly conversation about family.", "Acquaintance", "Describe family members you choose and ask back."),
        SpeakingSituation("invite_friend", "social", "Social", "Inviting a friend", "Invite a friend for a drink or meal.", "Friend", "Make the invite, pick a spot and confirm a time."),
        SpeakingSituation("choose_gift", "social", "Social", "Choosing a gift", "Pick a shared gift with a friend.", "Friend", "Discuss tastes, compare options and agree."),

        // Work (10)
        SpeakingSituation("introduce_yourself", "work", "Work", "Introducing yourself at work", "Meet a colleague on your first day.", "Colleague", "Share your role, ask about the team and build rapport."),
        SpeakingSituation("explain_task", "work", "Work", "Explaining a task", "Walk a colleague through an ordinary task.", "Colleague", "Explain purpose and steps, then confirm understanding."),
        SpeakingSituation("clarify_instructions", "work", "Work", "Clarifying instructions", "Spot one ambiguous detail in an assignment.", "Manager", "Identify the ambiguity, ask sharply and confirm."),
        SpeakingSituation("negotiate_deadline", "work", "Work", "Negotiating a deadline", "Ask for more time on a deliverable.", "Project manager", "State the constraint, propose options and agree."),
        SpeakingSituation("share_proposal", "work", "Work", "Sharing a proposal", "Pitch a small improvement to a team routine.", "Colleague", "Present the benefit, handle a concern and set next step."),
        SpeakingSituation("late_arrival", "work", "Work", "Saying you will be late", "Let a colleague know you are running behind.", "Colleague", "Explain briefly, give ETA and confirm coverage."),
        SpeakingSituation("work_update", "work", "Work", "Talking about your current work", "Give a crisp progress update.", "Colleague", "Summarize what is done, active work and next step."),
        SpeakingSituation("arrange_meeting", "work", "Work", "Arranging a meeting", "Book a quick routine meeting.", "Colleague", "Propose a slot, compare availability and confirm."),
        SpeakingSituation("colleague_help", "work", "Work", "Asking a colleague for help", "Ask how to handle a workplace task.", "Colleague", "State what you need, ask a clear question and confirm."),
        SpeakingSituation("break_chat", "work", "Work", "Chatting during a break", "Relaxed chat with a colleague on break.", "Colleague", "Start light conversation and keep it natural.")
    )

    fun byId(id: String?): SpeakingSituation? = id?.let { target -> ALL.firstOrNull { it.id == target } }
}
