package com.skillswap.exchange.main;

import com.skillswap.exchange.enums.*;
import com.skillswap.exchange.exceptions.*;
import com.skillswap.exchange.models.offerings.SkillOffering;
import com.skillswap.exchange.models.requests.ServiceRequest;
import com.skillswap.exchange.models.scheduling.Booking;
import com.skillswap.exchange.models.sessions.Session;
import com.skillswap.exchange.models.users.CommunityMember;
import com.skillswap.exchange.service.*;
import com.skillswap.exchange.service.MatchingService.MatchResult;
import com.skillswap.exchange.threads.*;
import com.skillswap.exchange.util.DBConnection;
import com.skillswap.exchange.util.LoggerUtil;
import com.skillswap.exchange.util.ValidationUtil;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/**
 * SkillSwap - Time-Based Skill Exchange Platform
 * Main application class with console-based menu system.
 *
 * Features:
 * - Static block to start 5 daemon threads
 * - Full menu-driven console interface
 * - User registration, login, dashboard
 * - Skill management, matching, bookings, sessions, wallet, reviews, community
 */
public class SkillSwapApp {

    // ====== Services ======
    private static final UserService userService = new UserService();
    private static final SkillOfferingService offeringService = new SkillOfferingService();
    private static final ServiceRequestService requestService = new ServiceRequestService();
    private static final MatchingService matchingService = new MatchingService();
    private static final BookingService bookingService = new BookingService();
    private static final SessionService sessionService = new SessionService();
    private static final TimeWalletService walletService = new TimeWalletService();
    private static final VerificationService verificationService = new VerificationService();
    private static final DisputeService disputeService = new DisputeService();
    private static final CommunityService communityService = new CommunityService();
    private static final AnalyticsService analyticsService = new AnalyticsService();
    private static final ReviewService reviewService = new ReviewService();

    // ====== Current logged-in user ======
    private static CommunityMember currentUser = null;
    private static double currentBalance = 0.0;
    private static double currentTrustScore = 0.0;

    // ====== Scanner ======
    private static final Scanner scanner = new Scanner(System.in);

    // ====== Static block: Start daemon threads ======
    static {
        LoggerUtil.info("🚀 Initializing SkillSwap background threads...");

        // Thread 1: SessionReminderThread (extends Thread)
        SessionReminderThread reminderThread = new SessionReminderThread();
        reminderThread.start();

        // Thread 2: RequestExpiryCheckerThread (implements Runnable)
        Thread expiryThread = new Thread(new RequestExpiryCheckerThread(), "RequestExpiryChecker");
        expiryThread.setDaemon(true);
        expiryThread.start();

        // Thread 3: TrustScoreUpdaterThread (implements Runnable)
        Thread trustThread = new Thread(new TrustScoreUpdaterThread(), "TrustScoreUpdater");
        trustThread.setDaemon(true);
        trustThread.start();

        // Thread 4: MatchingSuggestionThread (implements Runnable)
        Thread matchThread = new Thread(new MatchingSuggestionThread(), "MatchingSuggestion");
        matchThread.setDaemon(true);
        matchThread.start();

        // Thread 5: AnalyticsGeneratorThread (implements Runnable)
        Thread analyticsThread = new Thread(new AnalyticsGeneratorThread(), "AnalyticsGenerator");
        analyticsThread.setDaemon(true);
        analyticsThread.start();

        LoggerUtil.info("✅ All 5 background threads started as daemons");
    }

    // =========================================================================
    //  MAIN METHOD
    // =========================================================================
    public static void main(String[] args) {
        printBanner();
        mainMenuLoop();
        shutdown();
    }

    private static void printBanner() {
        System.out.println("\n" +
            "╔══════════════════════════════════════════════════════════════╗\n" +
            "║                                                            ║\n" +
            "║     ⏰  S K I L L S W A P  ⏰                              ║\n" +
            "║     Time-Based Skill Exchange Platform                     ║\n" +
            "║                                                            ║\n" +
            "║     Exchange skills, not money!                            ║\n" +
            "║     Every hour of teaching earns you an hour of learning   ║\n" +
            "║                                                            ║\n" +
            "╚══════════════════════════════════════════════════════════════╝\n");
    }

    // =========================================================================
    //  MAIN MENU
    // =========================================================================
    private static void mainMenuLoop() {
        boolean running = true;
        while (running) {
            System.out.println("\n╔══════════════════════════════════╗");
            System.out.println("║        📋 MAIN MENU              ║");
            System.out.println("╠══════════════════════════════════╣");
            System.out.println("║  1. 📝 Register                  ║");
            System.out.println("║  2. 🔑 Login                     ║");
            System.out.println("║  3. ❌ Exit                      ║");
            System.out.println("╚══════════════════════════════════╝");
            System.out.print("Choose an option: ");

            int choice = readInt();
            switch (choice) {
                case 1: handleRegister(); break;
                case 2: handleLogin(); break;
                case 3: running = false; break;
                default: System.out.println("❌ Invalid option. Please try again.");
            }
        }
    }

    // =========================================================================
    //  REGISTER
    // =========================================================================
    private static void handleRegister() {
        System.out.println("\n╔══════════════════════════════════╗");
        System.out.println("║       📝 USER REGISTRATION       ║");
        System.out.println("╚══════════════════════════════════╝");

        System.out.print("Full Name: ");
        String fullName = scanner.nextLine().trim();
        if (fullName.isEmpty()) { System.out.println("❌ Name cannot be empty."); return; }

        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        if (!ValidationUtil.isValidUsername(username)) {
            System.out.println("❌ Username must be 3-20 alphanumeric characters.");
            return;
        }

        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        if (!ValidationUtil.isValidEmail(email)) {
            System.out.println("❌ Invalid email format.");
            return;
        }

        System.out.print("Password (min 8 chars, 1 upper, 1 digit): ");
        String password = scanner.nextLine().trim();
        if (!ValidationUtil.isValidPassword(password)) {
            System.out.println("❌ Password must be at least 8 characters with 1 uppercase and 1 digit.");
            return;
        }

        System.out.print("Phone (10 digits): ");
        String phone = scanner.nextLine().trim();

        System.out.print("City: ");
        String city = scanner.nextLine().trim();

        System.out.print("Bio (brief description): ");
        String bio = scanner.nextLine().trim();

        try {
            CommunityMember user = userService.registerUser(fullName, username, email, password, phone, city, bio);
            System.out.println("\n✅ Registration successful!");
            System.out.println("   Welcome, " + user.getFullName() + "! 🎉");
            System.out.println("   You received 10.0 ⏰ welcome time credits!");
            System.out.println("   Please login to continue.");
        } catch (Exception e) {
            System.out.println("❌ Registration failed: " + e.getMessage());
        }
    }

    // =========================================================================
    //  LOGIN
    // =========================================================================
    private static void handleLogin() {
        System.out.println("\n╔══════════════════════════════════╗");
        System.out.println("║          🔑 USER LOGIN           ║");
        System.out.println("╚══════════════════════════════════╝");

        System.out.print("Username or Email: ");
        String identifier = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();

        try {
            currentUser = userService.loginUser(identifier, password);
            if (currentUser != null) {
                refreshUserInfo();
                System.out.println("\n✅ Login successful! Welcome back, " + currentUser.getFullName() + "! 🎉");
                userDashboardLoop();
            } else {
                System.out.println("❌ Invalid credentials. Please try again.");
            }
        } catch (Exception e) {
            System.out.println("❌ Login failed: " + e.getMessage());
        }
    }

    private static void refreshUserInfo() {
        try {
            currentBalance = walletService.getBalance(currentUser.getUserId());
            currentTrustScore = verificationService.getTrustScore(currentUser.getUserId());
        } catch (Exception e) {
            LoggerUtil.error("Failed to refresh user info", e);
        }
    }

    // =========================================================================
    //  USER DASHBOARD
    // =========================================================================
    private static void userDashboardLoop() {
        boolean loggedIn = true;
        while (loggedIn) {
            refreshUserInfo();
            printDashboardHeader();

            System.out.println("╔══════════════════════════════════════╗");
            System.out.println("║         📊 USER DASHBOARD            ║");
            System.out.println("╠══════════════════════════════════════╣");
            System.out.println("║  1. 🎯 My Skills & Offerings        ║");
            System.out.println("║  2. 🔍 Find Skills                  ║");
            System.out.println("║  3. 📋 My Requests                  ║");
            System.out.println("║  4. 📅 My Bookings & Sessions       ║");
            System.out.println("║  5. 💰 Time Wallet                  ║");
            System.out.println("║  6. ⭐ Reviews & Trust              ║");
            System.out.println("║  7. 👥 Community                    ║");
            System.out.println("║  8. 📊 Analytics                    ║");
            System.out.println("║  9. 🚪 Logout                       ║");
            System.out.println("╚══════════════════════════════════════╝");
            System.out.print("Choose an option: ");

            int choice = readInt();
            switch (choice) {
                case 1: mySkillsMenu(); break;
                case 2: findSkillsMenu(); break;
                case 3: myRequestsMenu(); break;
                case 4: bookingsAndSessionsMenu(); break;
                case 5: timeWalletMenu(); break;
                case 6: reviewsAndTrustMenu(); break;
                case 7: communityMenu(); break;
                case 8: analyticsMenu(); break;
                case 9:
                    currentUser = null;
                    loggedIn = false;
                    System.out.println("👋 Logged out successfully.");
                    break;
                default:
                    System.out.println("❌ Invalid option.");
            }
        }
    }

    private static void printDashboardHeader() {
        System.out.println("\n┌──────────────────────────────────────────────────┐");
        System.out.printf("│ User: %-15s | Credits: %.1f ⏰ | Trust: %.0f ⭐ │%n",
                currentUser.getUsername(), currentBalance, currentTrustScore);
        System.out.println("└──────────────────────────────────────────────────┘");
    }

    // =========================================================================
    //  1. MY SKILLS & OFFERINGS
    // =========================================================================
    private static void mySkillsMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n╔══════════════════════════════════════╗");
            System.out.println("║      🎯 MY SKILLS & OFFERINGS       ║");
            System.out.println("╠══════════════════════════════════════╣");
            System.out.println("║  1. View My Skills                   ║");
            System.out.println("║  2. Add a Skill to Profile           ║");
            System.out.println("║  3. View My Offerings                ║");
            System.out.println("║  4. Create New Offering              ║");
            System.out.println("║  5. Deactivate Offering              ║");
            System.out.println("║  6. ← Back                           ║");
            System.out.println("╚══════════════════════════════════════╝");
            System.out.print("Choose: ");

            int choice = readInt();
            try {
                switch (choice) {
                    case 1: viewMySkills(); break;
                    case 2: addSkillToProfile(); break;
                    case 3: viewMyOfferings(); break;
                    case 4: createOffering(); break;
                    case 5: deactivateOffering(); break;
                    case 6: back = true; break;
                    default: System.out.println("❌ Invalid option.");
                }
            } catch (Exception e) {
                System.out.println("❌ Error: " + e.getMessage());
            }
        }
    }

    private static void viewMySkills() {
        List<String[]> skills = offeringService.getUserSkills(currentUser.getUserId());
        if (skills.isEmpty()) {
            System.out.println("  📭 No skills added yet. Add skills to your profile!");
            return;
        }
        System.out.println("\n  🎯 Your Skills:");
        System.out.printf("  %-5s %-20s %-15s %-15s %-10s%n", "ID", "Skill", "Category", "Level", "Hours");
        System.out.println("  " + "-".repeat(65));
        for (String[] s : skills) {
            System.out.printf("  %-5s %-20s %-15s %-15s %-10s%n", s[0], s[1], s[2], s[3], s[4]);
        }
    }

    private static void addSkillToProfile() throws SQLException {
        // Show available skills
        List<String[]> skills = offeringService.getAllSkills();
        System.out.println("\n  📚 Available Skills:");
        System.out.printf("  %-5s %-25s %-15s%n", "ID", "Skill Name", "Category");
        System.out.println("  " + "-".repeat(45));
        for (String[] s : skills) {
            System.out.printf("  %-5s %-25s %-15s%n", s[0], s[1], s[2]);
        }

        System.out.print("\n  Skill ID: ");
        int skillId = readInt();
        System.out.println("  Levels: BEGINNER, INTERMEDIATE, EXPERT, MASTER");
        System.out.print("  Your Level: ");
        String level = scanner.nextLine().trim().toUpperCase();
        System.out.print("  Experience Hours: ");
        int hours = readInt();

        offeringService.addUserSkill(currentUser.getUserId(), skillId, level, hours, hours / 500.0);
        System.out.println("  ✅ Skill added to your profile!");
    }

    private static void viewMyOfferings() throws SQLException {
        List<SkillOffering> offerings = offeringService.getOfferingsByProvider(currentUser.getUserId());
        if (offerings.isEmpty()) {
            System.out.println("  📭 No offerings yet. Create one to start teaching!");
            return;
        }
        System.out.println("\n  📦 Your Offerings:");
        System.out.printf("  %-5s %-30s %-10s %-10s %-8s%n", "ID", "Title", "Duration", "Mode", "Active");
        System.out.println("  " + "-".repeat(65));
        for (SkillOffering o : offerings) {
            System.out.printf("  %-5d %-30s %-10d min %-10s %-8s%n",
                o.getOfferingId(), o.getTitle(), o.getDurationMinutes(),
                o.getServiceMode(), o.isActive() ? "Yes" : "No");
        }
    }

    private static void createOffering() throws SQLException {
        List<String[]> skills = offeringService.getAllSkills();
        System.out.println("\n  📚 Available Skills:");
        for (String[] s : skills) {
            System.out.printf("  %s. %s (%s)%n", s[0], s[1], s[2]);
        }

        System.out.print("\n  Skill ID: ");
        int skillId = readInt();
        System.out.print("  Title: ");
        String title = scanner.nextLine().trim();
        System.out.print("  Description: ");
        String desc = scanner.nextLine().trim();
        System.out.print("  Duration (minutes): ");
        int duration = readInt();
        System.out.println("  Mode (ONLINE/OFFLINE/HYBRID): ");
        String mode = scanner.nextLine().trim();
        System.out.print("  Max Participants: ");
        int maxP = readInt();
        System.out.print("  Prerequisites (or 'none'): ");
        String prereqs = scanner.nextLine().trim();

        SkillOffering offering = offeringService.createOffering(
            currentUser.getUserId(), skillId, title, desc, duration, mode, maxP, prereqs
        );
        System.out.println("  ✅ Offering created: #" + offering.getOfferingId());
    }

    private static void deactivateOffering() throws SQLException {
        viewMyOfferings();
        System.out.print("  Offering ID to deactivate: ");
        int id = readInt();
        offeringService.deactivateOffering(id);
        System.out.println("  ✅ Offering deactivated.");
    }

    // =========================================================================
    //  2. FIND SKILLS
    // =========================================================================
    private static void findSkillsMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n╔══════════════════════════════════════╗");
            System.out.println("║         🔍 FIND SKILLS               ║");
            System.out.println("╠══════════════════════════════════════╣");
            System.out.println("║  1. Browse All Offerings             ║");
            System.out.println("║  2. Search by Category               ║");
            System.out.println("║  3. Find Matches for My Request      ║");
            System.out.println("║  4. ← Back                           ║");
            System.out.println("╚══════════════════════════════════════╝");
            System.out.print("Choose: ");

            int choice = readInt();
            try {
                switch (choice) {
                    case 1: browseAllOfferings(); break;
                    case 2: searchByCategory(); break;
                    case 3: findMatchesForRequest(); break;
                    case 4: back = true; break;
                    default: System.out.println("❌ Invalid option.");
                }
            } catch (Exception e) {
                System.out.println("❌ Error: " + e.getMessage());
            }
        }
    }

    private static void browseAllOfferings() throws SQLException {
        List<SkillOffering> offerings = offeringService.getAllActiveOfferings();
        if (offerings.isEmpty()) {
            System.out.println("  📭 No active offerings available.");
            return;
        }
        System.out.println("\n  🔍 Available Offerings:");
        System.out.printf("  %-5s %-30s %-10s %-10s %-10s%n", "ID", "Title", "Duration", "Mode", "Provider");
        System.out.println("  " + "-".repeat(70));
        for (SkillOffering o : offerings) {
            System.out.printf("  %-5d %-30s %-10d min %-10s User #%-5d%n",
                o.getOfferingId(), o.getTitle(), o.getDurationMinutes(),
                o.getServiceMode(), o.getProviderId());
        }
    }

    private static void searchByCategory() throws SQLException {
        System.out.println("  Categories: TECHNOLOGY, ARTS, EDUCATION, HEALTH, FINANCE, SERVICES");
        System.out.print("  Enter category: ");
        String cat = scanner.nextLine().trim().toUpperCase();
        List<SkillOffering> offerings = offeringService.getOfferingsByCategory(cat);
        if (offerings.isEmpty()) {
            System.out.println("  📭 No offerings in " + cat + " category.");
            return;
        }
        System.out.println("\n  🔍 Offerings in " + cat + ":");
        for (SkillOffering o : offerings) {
            System.out.printf("  #%-5d %-30s | %d min | %s%n",
                o.getOfferingId(), o.getTitle(), o.getDurationMinutes(), o.getServiceMode());
        }
    }

    private static void findMatchesForRequest() throws SQLException {
        // Show user's open requests
        List<ServiceRequest> requests = requestService.getRequestsBySeeker(currentUser.getUserId());
        List<ServiceRequest> openReqs = new java.util.ArrayList<>();
        for (ServiceRequest r : requests) {
            if (r.getStatus() == RequestStatus.OPEN) openReqs.add(r);
        }
        if (openReqs.isEmpty()) {
            System.out.println("  📭 No open requests. Create a request first in 'My Requests'.");
            return;
        }
        System.out.println("\n  Your open requests:");
        for (ServiceRequest r : openReqs) {
            System.out.printf("  #%-5d %s (Skill #%d)%n", r.getRequestId(), r.getDescription(), r.getSkillId());
        }

        System.out.print("  Request ID to find matches: ");
        int requestId = readInt();

        List<MatchResult> matches = matchingService.findTopMatches(requestId, 10);
        if (matches.isEmpty()) {
            System.out.println("  📭 No matches found for this request.");
            return;
        }
        System.out.println("\n  🎯 Top Matches:");
        System.out.printf("  %-5s %-30s %-10s %-10s %-10s%n", "Rank", "Offering", "Score", "Rating", "Provider");
        System.out.println("  " + "-".repeat(70));
        int rank = 1;
        for (MatchResult m : matches) {
            System.out.printf("  %-5d %-30s %-10.1f%% %-10.1f⭐ User #%-5d%n",
                rank++, m.getOfferingTitle(), m.getMatchScore(), m.getProviderRating(), m.getProviderId());
        }
    }

    // =========================================================================
    //  3. MY REQUESTS
    // =========================================================================
    private static void myRequestsMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n╔══════════════════════════════════════╗");
            System.out.println("║         📋 MY REQUESTS               ║");
            System.out.println("╠══════════════════════════════════════╣");
            System.out.println("║  1. View My Requests                 ║");
            System.out.println("║  2. Create New Request               ║");
            System.out.println("║  3. Cancel a Request                 ║");
            System.out.println("║  4. Browse Open Requests (others)    ║");
            System.out.println("║  5. ← Back                           ║");
            System.out.println("╚══════════════════════════════════════╝");
            System.out.print("Choose: ");

            int choice = readInt();
            try {
                switch (choice) {
                    case 1: viewMyRequests(); break;
                    case 2: createRequest(); break;
                    case 3: cancelRequest(); break;
                    case 4: browseOpenRequests(); break;
                    case 5: back = true; break;
                    default: System.out.println("❌ Invalid option.");
                }
            } catch (Exception e) {
                System.out.println("❌ Error: " + e.getMessage());
            }
        }
    }

    private static void viewMyRequests() throws SQLException {
        List<ServiceRequest> requests = requestService.getRequestsBySeeker(currentUser.getUserId());
        if (requests.isEmpty()) {
            System.out.println("  📭 No requests yet.");
            return;
        }
        System.out.println("\n  📋 Your Requests:");
        System.out.printf("  %-5s %-30s %-10s %-12s %-10s%n", "ID", "Description", "Duration", "Status", "Mode");
        System.out.println("  " + "-".repeat(70));
        for (ServiceRequest r : requests) {
            System.out.printf("  %-5d %-30s %-10d min %-12s %-10s%n",
                r.getRequestId(), truncate(r.getDescription(), 28), r.getDurationMinutes(),
                r.getStatus(), r.getServiceMode());
        }
    }

    private static void createRequest() throws SQLException {
        List<String[]> skills = offeringService.getAllSkills();
        System.out.println("\n  📚 Available Skills:");
        for (String[] s : skills) {
            System.out.printf("  %s. %s (%s)%n", s[0], s[1], s[2]);
        }

        System.out.print("\n  Skill ID: ");
        int skillId = readInt();
        System.out.print("  Description: ");
        String desc = scanner.nextLine().trim();
        System.out.print("  Duration (minutes): ");
        int duration = readInt();
        System.out.println("  Mode (ONLINE/OFFLINE/HYBRID): ");
        String mode = scanner.nextLine().trim();
        System.out.print("  Preferred Schedule: ");
        String schedule = scanner.nextLine().trim();

        ServiceRequest request = requestService.createRequest(
            currentUser.getUserId(), skillId, desc, duration, mode, schedule
        );
        System.out.println("  ✅ Request created: #" + request.getRequestId());
    }

    private static void cancelRequest() throws SQLException {
        viewMyRequests();
        System.out.print("  Request ID to cancel: ");
        int id = readInt();
        requestService.cancelRequest(id, currentUser.getUserId());
        System.out.println("  ✅ Request cancelled.");
    }

    private static void browseOpenRequests() throws SQLException {
        List<ServiceRequest> requests = requestService.getOpenRequests();
        if (requests.isEmpty()) {
            System.out.println("  📭 No open requests from other users.");
            return;
        }
        System.out.println("\n  📋 Open Requests:");
        System.out.printf("  %-5s %-30s %-10s %-10s %-10s%n", "ID", "Description", "Duration", "Mode", "Seeker");
        System.out.println("  " + "-".repeat(70));
        for (ServiceRequest r : requests) {
            System.out.printf("  %-5d %-30s %-10d min %-10s User #%-5d%n",
                r.getRequestId(), truncate(r.getDescription(), 28), r.getDurationMinutes(),
                r.getServiceMode(), r.getSeekerId());
        }
    }

    // =========================================================================
    //  4. BOOKINGS & SESSIONS
    // =========================================================================
    private static void bookingsAndSessionsMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n╔══════════════════════════════════════╗");
            System.out.println("║     📅 BOOKINGS & SESSIONS          ║");
            System.out.println("╠══════════════════════════════════════╣");
            System.out.println("║  1. View My Bookings                 ║");
            System.out.println("║  2. Create a Booking                 ║");
            System.out.println("║  3. Confirm a Booking (as provider)  ║");
            System.out.println("║  4. Cancel a Booking                 ║");
            System.out.println("║  5. Start a Session                  ║");
            System.out.println("║  6. Complete a Session               ║");
            System.out.println("║  7. View My Sessions                 ║");
            System.out.println("║  8. ← Back                           ║");
            System.out.println("╚══════════════════════════════════════╝");
            System.out.print("Choose: ");

            int choice = readInt();
            try {
                switch (choice) {
                    case 1: viewMyBookings(); break;
                    case 2: createBooking(); break;
                    case 3: confirmBooking(); break;
                    case 4: cancelBooking(); break;
                    case 5: startSession(); break;
                    case 6: completeSession(); break;
                    case 7: viewMySessions(); break;
                    case 8: back = true; break;
                    default: System.out.println("❌ Invalid option.");
                }
            } catch (BookingConflictException e) {
                System.out.println("⚠️ Booking conflict: " + e.getMessage());
            } catch (SessionCompletionException e) {
                System.out.println("⚠️ Session error: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("❌ Error: " + e.getMessage());
            }
        }
    }

    private static void viewMyBookings() throws SQLException {
        List<Booking> bookings = bookingService.getBookingsByUser(currentUser.getUserId());
        if (bookings.isEmpty()) {
            System.out.println("  📭 No bookings yet.");
            return;
        }
        System.out.println("\n  📅 Your Bookings:");
        System.out.printf("  %-5s %-12s %-8s %-8s %-12s %-10s%n", "ID", "Date", "Start", "End", "Status", "Role");
        System.out.println("  " + "-".repeat(60));
        for (Booking b : bookings) {
            String role = (b.getProviderId() == currentUser.getUserId()) ? "Provider" : "Seeker";
            System.out.printf("  %-5d %-12s %-8s %-8s %-12s %-10s%n",
                b.getBookingId(), b.getBookingDate(), b.getStartTime(), b.getEndTime(),
                b.getStatus(), role);
        }
    }

    private static void createBooking() throws SQLException, BookingConflictException {
        // Browse offerings first
        browseAllOfferings();

        System.out.print("\n  Offering ID to book: ");
        int offeringId = readInt();

        SkillOffering offering = offeringService.getOfferingById(offeringId);
        if (offering == null) {
            System.out.println("  ❌ Offering not found.");
            return;
        }

        System.out.print("  Booking Date (YYYY-MM-DD): ");
        String dateStr = scanner.nextLine().trim();
        LocalDate date;
        try {
            date = LocalDate.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException e) {
            System.out.println("  ❌ Invalid date format. Use YYYY-MM-DD.");
            return;
        }

        System.out.print("  Start Time (HH:MM): ");
        String startStr = scanner.nextLine().trim();
        LocalTime startTime;
        try {
            startTime = LocalTime.parse(startStr, DateTimeFormatter.ofPattern("HH:mm"));
        } catch (DateTimeParseException e) {
            System.out.println("  ❌ Invalid time format. Use HH:MM.");
            return;
        }

        LocalTime endTime = startTime.plusMinutes(offering.getDurationMinutes());

        System.out.print("  Location (or 'online'): ");
        String location = scanner.nextLine().trim();

        Booking booking = bookingService.createBooking(
            currentUser.getUserId(), offering.getProviderId(), offeringId,
            null, date, startTime, endTime, location
        );
        System.out.println("  ✅ Booking created: #" + booking.getBookingId());
        System.out.println("  Waiting for provider confirmation...");
    }

    private static void confirmBooking() throws SQLException {
        // Show pending bookings where user is provider
        List<Booking> bookings = bookingService.getBookingsByUser(currentUser.getUserId());
        System.out.println("\n  📅 Pending Bookings (as Provider):");
        boolean found = false;
        for (Booking b : bookings) {
            if (b.getProviderId() == currentUser.getUserId() && "PENDING".equals(b.getStatus())) {
                System.out.printf("  #%-5d | %s | %s - %s | Seeker: User #%d%n",
                    b.getBookingId(), b.getBookingDate(), b.getStartTime(), b.getEndTime(), b.getSeekerId());
                found = true;
            }
        }
        if (!found) {
            System.out.println("  📭 No pending bookings to confirm.");
            return;
        }

        System.out.print("  Booking ID to confirm: ");
        int id = readInt();
        bookingService.confirmBooking(id, currentUser.getUserId());
        System.out.println("  ✅ Booking confirmed!");
    }

    private static void cancelBooking() throws SQLException {
        viewMyBookings();
        System.out.print("  Booking ID to cancel: ");
        int id = readInt();
        bookingService.cancelBooking(id, currentUser.getUserId());
        System.out.println("  ✅ Booking cancelled.");
    }

    private static void startSession() throws SQLException {
        // Show confirmed bookings
        List<Booking> bookings = bookingService.getBookingsByUser(currentUser.getUserId());
        System.out.println("\n  📅 Confirmed Bookings (ready to start):");
        boolean found = false;
        for (Booking b : bookings) {
            if ("CONFIRMED".equals(b.getStatus())) {
                String role = (b.getProviderId() == currentUser.getUserId()) ? "Provider" : "Seeker";
                System.out.printf("  #%-5d | %s | %s - %s | %s%n",
                    b.getBookingId(), b.getBookingDate(), b.getStartTime(), b.getEndTime(), role);
                found = true;
            }
        }
        if (!found) {
            System.out.println("  📭 No confirmed bookings to start.");
            return;
        }

        System.out.print("  Booking ID to start session: ");
        int bookingId = readInt();
        Session session = sessionService.startSession(bookingId);
        System.out.println("  ✅ Session started: #" + session.getSessionId());
        System.out.println("  ⏱️ Timer is running... Complete the session when done.");
    }

    private static void completeSession() throws SessionCompletionException, SQLException {
        viewMySessions();
        System.out.print("  Session ID to complete: ");
        int sessionId = readInt();
        System.out.print("  Actual Duration (minutes): ");
        int duration = readInt();
        System.out.print("  Rate the provider (1-5): ");
        double rating = readDouble();
        System.out.print("  Feedback: ");
        String feedback = scanner.nextLine().trim();

        sessionService.completeSession(sessionId, duration, rating, feedback);
        refreshUserInfo();
        System.out.println("  ✅ Session completed! Credits transferred.");
        System.out.println("  💰 Your new balance: " + currentBalance + " ⏰");
    }

    private static void viewMySessions() throws SQLException {
        List<Session> sessions = sessionService.getSessionsByUser(currentUser.getUserId());
        if (sessions.isEmpty()) {
            System.out.println("  📭 No sessions yet.");
            return;
        }
        System.out.println("\n  🎓 Your Sessions:");
        System.out.printf("  %-5s %-12s %-12s %-10s %-10s%n", "ID", "Start", "Status", "Duration", "Credits");
        System.out.println("  " + "-".repeat(55));
        for (Session s : sessions) {
            System.out.printf("  %-5d %-12s %-12s %-10d %-10.1f%n",
                s.getSessionId(), s.getStartTime() != null ? s.getStartTime().toString().substring(0, 10) : "N/A",
                s.getStatus(), s.getDurationMinutes(), s.getCreditsExchanged());
        }
    }

    // =========================================================================
    //  5. TIME WALLET
    // =========================================================================
    private static void timeWalletMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n╔══════════════════════════════════════╗");
            System.out.println("║         💰 TIME WALLET               ║");
            System.out.println("╠══════════════════════════════════════╣");
            System.out.println("║  1. View Balance & Details           ║");
            System.out.println("║  2. Transaction History              ║");
            System.out.println("║  3. Transfer Credits                 ║");
            System.out.println("║  4. ← Back                           ║");
            System.out.println("╚══════════════════════════════════════╝");
            System.out.print("Choose: ");

            int choice = readInt();
            try {
                switch (choice) {
                    case 1: viewWalletDetails(); break;
                    case 2: viewTransactionHistory(); break;
                    case 3: transferCredits(); break;
                    case 4: back = true; break;
                    default: System.out.println("❌ Invalid option.");
                }
            } catch (TransferFailedException e) {
                System.out.println("⚠️ Transfer failed: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("❌ Error: " + e.getMessage());
            }
        }
    }

    private static void viewWalletDetails() throws SQLException {
        double[] details = walletService.getWalletDetails(currentUser.getUserId());
        System.out.println("\n  💰 Time Wallet Details:");
        System.out.println("  ┌─────────────────────────────────┐");
        System.out.printf("  │ Current Balance:  %8.1f ⏰    │%n", details[0]);
        System.out.printf("  │ Total Earned:     %8.1f ⏰    │%n", details[1]);
        System.out.printf("  │ Total Spent:      %8.1f ⏰    │%n", details[2]);
        System.out.printf("  │ Lifetime Earned:  %8.1f ⏰    │%n", details[3]);
        System.out.println("  └─────────────────────────────────┘");
    }

    private static void viewTransactionHistory() {
        List<String[]> history = walletService.getTransactionHistory(currentUser.getUserId());
        if (history.isEmpty()) {
            System.out.println("  📭 No transactions yet.");
            return;
        }
        System.out.println("\n  📜 Transaction History (last 20):");
        System.out.printf("  %-5s %-12s %-8s %-30s %-20s%n", "ID", "Type", "Amount", "Description", "Date");
        System.out.println("  " + "-".repeat(80));
        for (String[] t : history) {
            System.out.printf("  %-5s %-12s %-8s %-30s %-20s%n",
                t[0], t[1], t[2], truncate(t[3], 28), t[4].substring(0, 16));
        }
    }

    private static void transferCredits() throws TransferFailedException, SQLException {
        System.out.print("  Recipient User ID: ");
        int toUserId = readInt();
        System.out.print("  Amount to transfer: ");
        double amount = readDouble();
        System.out.print("  Description: ");
        String desc = scanner.nextLine().trim();

        walletService.transferCredits(currentUser.getUserId(), toUserId, amount, desc);
        refreshUserInfo();
        System.out.println("  ✅ Transfer successful! New balance: " + currentBalance + " ⏰");
    }

    // =========================================================================
    //  6. REVIEWS & TRUST
    // =========================================================================
    private static void reviewsAndTrustMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n╔══════════════════════════════════════╗");
            System.out.println("║       ⭐ REVIEWS & TRUST            ║");
            System.out.println("╠══════════════════════════════════════╣");
            System.out.println("║  1. View Reviews About Me            ║");
            System.out.println("║  2. View My Endorsements             ║");
            System.out.println("║  3. Endorse a User                   ║");
            System.out.println("║  4. View My Badges                   ║");
            System.out.println("║  5. View My Trust Score              ║");
            System.out.println("║  6. ← Back                           ║");
            System.out.println("╚══════════════════════════════════════╝");
            System.out.print("Choose: ");

            int choice = readInt();
            try {
                switch (choice) {
                    case 1: viewReviewsAboutMe(); break;
                    case 2: viewMyEndorsements(); break;
                    case 3: endorseUser(); break;
                    case 4: viewMyBadges(); break;
                    case 5: viewTrustScore(); break;
                    case 6: back = true; break;
                    default: System.out.println("❌ Invalid option.");
                }
            } catch (Exception e) {
                System.out.println("❌ Error: " + e.getMessage());
            }
        }
    }

    private static void viewReviewsAboutMe() throws SQLException {
        List<String[]> reviews = reviewService.getReviewsForUser(currentUser.getUserId());
        if (reviews.isEmpty()) {
            System.out.println("  📭 No reviews yet.");
            return;
        }
        System.out.println("\n  ⭐ Reviews About You:");
        for (String[] r : reviews) {
            System.out.printf("  Session #%s | Rating: %s⭐ | By: %s%n", r[0], r[1], r[2]);
            System.out.println("    💬 " + r[3]);
        }
        double avg = reviewService.getAverageRating(currentUser.getUserId());
        System.out.printf("\n  📊 Average Rating: %.1f ⭐%n", avg);
    }

    private static void viewMyEndorsements() throws SQLException {
        List<String[]> endorsements = verificationService.getUserEndorsements(currentUser.getUserId());
        if (endorsements.isEmpty()) {
            System.out.println("  📭 No endorsements yet.");
            return;
        }
        System.out.println("\n  🏅 Your Endorsements:");
        for (String[] e : endorsements) {
            System.out.printf("  Skill: %s | By: %s | %s%n", e[0], e[1], e[2]);
        }
    }

    private static void endorseUser() throws SQLException {
        System.out.print("  User ID to endorse: ");
        int userId = readInt();
        System.out.print("  Skill ID: ");
        int skillId = readInt();
        System.out.print("  Comments: ");
        String comments = scanner.nextLine().trim();

        verificationService.addEndorsement(currentUser.getUserId(), userId, skillId, comments);
        System.out.println("  ✅ Endorsement added!");
    }

    private static void viewMyBadges() throws SQLException {
        List<String[]> badges = verificationService.getUserBadges(currentUser.getUserId());
        if (badges.isEmpty()) {
            System.out.println("  📭 No badges earned yet. Keep participating!");
            return;
        }
        System.out.println("\n  🏅 Your Badges:");
        for (String[] b : badges) {
            System.out.printf("  🏅 %s - %s%n", b[0], b[1]);
        }
    }

    private static void viewTrustScore() throws SQLException {
        double score = verificationService.getTrustScore(currentUser.getUserId());
        System.out.println("\n  ⭐ Your Trust Score: " + String.format("%.1f", score) + " / 100");
        if (score >= 80) System.out.println("  🌟 Excellent! You're a trusted community member.");
        else if (score >= 60) System.out.println("  👍 Good standing. Keep up the great work!");
        else if (score >= 40) System.out.println("  📈 Building trust. Complete more sessions!");
        else System.out.println("  🔨 New member. Start exchanging skills to build trust!");
    }

    // =========================================================================
    //  7. COMMUNITY
    // =========================================================================
    private static void communityMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n╔══════════════════════════════════════╗");
            System.out.println("║         👥 COMMUNITY                 ║");
            System.out.println("╠══════════════════════════════════════╣");
            System.out.println("║  1. Skill Circles                    ║");
            System.out.println("║  2. Community Events                 ║");
            System.out.println("║  3. Discussions                      ║");
            System.out.println("║  4. Success Stories                  ║");
            System.out.println("║  5. Raise a Dispute                  ║");
            System.out.println("║  6. View My Disputes                 ║");
            System.out.println("║  7. ← Back                           ║");
            System.out.println("╚══════════════════════════════════════╝");
            System.out.print("Choose: ");

            int choice = readInt();
            try {
                switch (choice) {
                    case 1: skillCirclesMenu(); break;
                    case 2: eventsMenu(); break;
                    case 3: discussionsMenu(); break;
                    case 4: successStoriesMenu(); break;
                    case 5: raiseDispute(); break;
                    case 6: viewMyDisputes(); break;
                    case 7: back = true; break;
                    default: System.out.println("❌ Invalid option.");
                }
            } catch (Exception e) {
                System.out.println("❌ Error: " + e.getMessage());
            }
        }
    }

    private static void skillCirclesMenu() throws SQLException {
        System.out.println("\n  👥 Skill Circles:");
        List<String[]> circles = communityService.getSkillCircles();
        if (circles.isEmpty()) {
            System.out.println("  📭 No skill circles yet.");
        } else {
            for (String[] c : circles) {
                System.out.printf("  #%s %s (%s) - %s%n", c[0], c[1], c[2], c[3]);
            }
        }
        System.out.println("\n  1. Create Skill Circle  2. Join Circle  3. Back");
        System.out.print("  Choose: ");
        int ch = readInt();
        if (ch == 1) {
            System.out.print("  Circle Name: ");
            String name = scanner.nextLine().trim();
            System.out.print("  Description: ");
            String desc = scanner.nextLine().trim();
            System.out.print("  Category: ");
            String cat = scanner.nextLine().trim();
            communityService.createSkillCircle(name, desc, cat, currentUser.getUserId());
            System.out.println("  ✅ Skill circle created!");
        } else if (ch == 2) {
            System.out.print("  Circle ID to join: ");
            int circleId = readInt();
            communityService.joinSkillCircle(circleId, currentUser.getUserId(), "MEMBER");
            System.out.println("  ✅ Joined skill circle!");
        }
    }

    private static void eventsMenu() throws SQLException {
        System.out.println("\n  🎉 Upcoming Events:");
        List<String[]> events = communityService.getUpcomingEvents();
        if (events.isEmpty()) {
            System.out.println("  📭 No upcoming events.");
        } else {
            for (String[] e : events) {
                System.out.printf("  #%s %s | %s | %s | Max: %s%n", e[0], e[1], e[2], e[3], e[4]);
            }
        }
        System.out.println("\n  1. Create Event  2. Join Event  3. Back");
        System.out.print("  Choose: ");
        int ch = readInt();
        if (ch == 1) {
            System.out.print("  Event Title: ");
            String title = scanner.nextLine().trim();
            System.out.print("  Description: ");
            String desc = scanner.nextLine().trim();
            System.out.print("  Date & Time (YYYY-MM-DD HH:MM): ");
            String dtStr = scanner.nextLine().trim();
            Timestamp eventDate;
            try {
                eventDate = Timestamp.valueOf(dtStr.replace("T", " ") + ":00");
            } catch (Exception e) {
                System.out.println("  ❌ Invalid date format.");
                return;
            }
            System.out.print("  Location: ");
            String loc = scanner.nextLine().trim();
            System.out.print("  Max Participants: ");
            int maxP = readInt();
            communityService.createEvent(title, desc, currentUser.getUserId(), eventDate, loc, maxP);
            System.out.println("  ✅ Event created!");
        } else if (ch == 2) {
            System.out.print("  Event ID to join: ");
            int eventId = readInt();
            communityService.joinEvent(eventId, currentUser.getUserId());
            System.out.println("  ✅ Joined event!");
        }
    }

    private static void discussionsMenu() throws SQLException {
        System.out.println("\n  💬 Discussions:");
        System.out.print("  Circle ID (or 0 for all): ");
        int circleId = readInt();
        if (circleId > 0) {
            List<String[]> discussions = communityService.getDiscussions(circleId);
            if (discussions.isEmpty()) {
                System.out.println("  📭 No discussions in this circle.");
            } else {
                for (String[] d : discussions) {
                    System.out.printf("  #%s %s | By: %s | %s%n", d[0], d[1], d[2], d[3]);
                }
            }
            System.out.println("\n  1. Create Discussion  2. Back");
            System.out.print("  Choose: ");
            int ch = readInt();
            if (ch == 1) {
                System.out.print("  Title: ");
                String title = scanner.nextLine().trim();
                System.out.print("  Content: ");
                String content = scanner.nextLine().trim();
                communityService.createDiscussion(circleId, currentUser.getUserId(), title, content);
                System.out.println("  ✅ Discussion posted!");
            }
        }
    }

    private static void successStoriesMenu() throws SQLException {
        System.out.println("\n  🌟 Success Stories:");
        List<String[]> stories = communityService.getSuccessStories();
        if (stories.isEmpty()) {
            System.out.println("  📭 No success stories yet. Be the first!");
        } else {
            for (String[] s : stories) {
                System.out.printf("  🌟 %s by %s%n", s[0], s[1]);
                System.out.println("     " + truncate(s[2], 60));
            }
        }
        System.out.println("\n  1. Share Your Story  2. Back");
        System.out.print("  Choose: ");
        int ch = readInt();
        if (ch == 1) {
            System.out.print("  Session ID: ");
            int sessionId = readInt();
            System.out.print("  Title: ");
            String title = scanner.nextLine().trim();
            System.out.print("  Your Story: ");
            String story = scanner.nextLine().trim();
            communityService.shareSuccessStory(currentUser.getUserId(), sessionId, title, story);
            System.out.println("  ✅ Success story shared!");
        }
    }

    private static void raiseDispute() throws SQLException {
        System.out.print("  Session ID: ");
        int sessionId = readInt();
        System.out.print("  Reason: ");
        String reason = scanner.nextLine().trim();
        System.out.print("  Description: ");
        String desc = scanner.nextLine().trim();
        try {
            disputeService.raiseDispute(sessionId, currentUser.getUserId(), reason, desc);
            System.out.println("  ✅ Dispute raised. Our team will review it.");
        } catch (DisputeAlreadyExistsException e) {
            System.out.println("  ⚠️ " + e.getMessage());
        }
    }

    private static void viewMyDisputes() throws SQLException {
        List<String[]> disputes = disputeService.getDisputesByUser(currentUser.getUserId());
        if (disputes.isEmpty()) {
            System.out.println("  📭 No disputes.");
            return;
        }
        System.out.println("\n  ⚖️ Your Disputes:");
        for (String[] d : disputes) {
            System.out.printf("  #%s | Session #%s | Status: %s | %s%n", d[0], d[1], d[2], d[3]);
        }
    }

    // =========================================================================
    //  8. ANALYTICS
    // =========================================================================
    private static void analyticsMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n╔══════════════════════════════════════╗");
            System.out.println("║         📊 ANALYTICS                 ║");
            System.out.println("╠══════════════════════════════════════╣");
            System.out.println("║  1. My Analytics                     ║");
            System.out.println("║  2. Leaderboard                      ║");
            System.out.println("║  3. Popular Skills                   ║");
            System.out.println("║  4. ← Back                           ║");
            System.out.println("╚══════════════════════════════════════╝");
            System.out.print("Choose: ");

            int choice = readInt();
            try {
                switch (choice) {
                    case 1: viewMyAnalytics(); break;
                    case 2: viewLeaderboard(); break;
                    case 3: viewPopularSkills(); break;
                    case 4: back = true; break;
                    default: System.out.println("❌ Invalid option.");
                }
            } catch (Exception e) {
                System.out.println("❌ Error: " + e.getMessage());
            }
        }
    }

    private static void viewMyAnalytics() throws SQLException {
        String[] a = analyticsService.getUserAnalytics(currentUser.getUserId());
        if (a == null) {
            System.out.println("  📭 No analytics data yet.");
            return;
        }
        System.out.println("\n  📊 Your Analytics:");
        System.out.println("  ┌─────────────────────────────────────┐");
        System.out.println("  │ Sessions Completed:  " + padRight(a[0], 15) + " │");
        System.out.println("  │ Sessions Cancelled:  " + padRight(a[1], 15) + " │");
        System.out.println("  │ Hours Exchanged:     " + padRight(a[2], 15) + " │");
        System.out.println("  │ Average Rating:      " + padRight(a[3] + " ⭐", 15) + " │");
        System.out.println("  │ Skills Taught:       " + padRight(a[4], 15) + " │");
        System.out.println("  │ Skills Learned:      " + padRight(a[5], 15) + " │");
        System.out.println("  │ Total Earned:        " + padRight(a[6] + " ⏰", 15) + " │");
        System.out.println("  │ Total Spent:         " + padRight(a[7] + " ⏰", 15) + " │");
        System.out.println("  └─────────────────────────────────────┘");
    }

    private static void viewLeaderboard() throws SQLException {
        List<String[]> leaders = analyticsService.getLeaderboard(10);
        if (leaders.isEmpty()) {
            System.out.println("  📭 No leaderboard data yet.");
            return;
        }
        System.out.println("\n  🏆 Leaderboard (Top 10):");
        System.out.printf("  %-5s %-20s %-15s %-10s%n", "Rank", "User", "Hours", "Rating");
        System.out.println("  " + "-".repeat(55));
        int rank = 1;
        for (String[] l : leaders) {
            System.out.printf("  %-5d %-20s %-15s %-10s⭐%n", rank++, l[0], l[1], l[2]);
        }
    }

    private static void viewPopularSkills() throws SQLException {
        List<String[]> skills = analyticsService.getPopularSkills(10);
        if (skills.isEmpty()) {
            System.out.println("  📭 No skill analytics yet.");
            return;
        }
        System.out.println("\n  🔥 Popular Skills:");
        System.out.printf("  %-5s %-25s %-15s %-10s %-10s%n", "Rank", "Skill", "Sessions", "Rating", "Providers");
        System.out.println("  " + "-".repeat(70));
        int rank = 1;
        for (String[] s : skills) {
            System.out.printf("  %-5d %-25s %-15s %-10s⭐ %-10s%n", rank++, s[0], s[1], s[2], s[3]);
        }
    }

    // =========================================================================
    //  UTILITY METHODS
    // =========================================================================
    private static int readInt() {
        try {
            String line = scanner.nextLine().trim();
            return Integer.parseInt(line);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static double readDouble() {
        try {
            String line = scanner.nextLine().trim();
            return Double.parseDouble(line);
        } catch (NumberFormatException e) {
            return -1.0;
        }
    }

    private static String truncate(String str, int maxLen) {
        if (str == null) return "";
        return str.length() > maxLen ? str.substring(0, maxLen - 2) + ".." : str;
    }

    private static String padRight(String str, int len) {
        if (str == null) str = "";
        return String.format("%-" + len + "s", str);
    }

    private static void shutdown() {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║  Thank you for using SkillSwap! 👋              ║");
        System.out.println("║  Keep exchanging skills, keep growing! 🌱       ║");
        System.out.println("╚══════════════════════════════════════════════════╝\n");
        LoggerUtil.info("SkillSwap application shutting down...");
        try {
            DBConnection.getInstance().getConnection().close();
        } catch (Exception e) {
            // Ignore on shutdown
        }
        scanner.close();
    }
}
