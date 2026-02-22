-- =============================================
-- SkillSwap Database Schema
-- PostgreSQL
-- =============================================

-- 1. users
CREATE TABLE users (
    user_id SERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100),
    phone VARCHAR(15),
    address TEXT,
    city VARCHAR(50),
    pincode VARCHAR(10),
    latitude DECIMAL(10, 8),
    longitude DECIMAL(11, 8),
    user_type VARCHAR(20) NOT NULL,
    bio TEXT,
    profile_photo_url VARCHAR(255),
    is_active BOOLEAN DEFAULT TRUE,
    is_verified BOOLEAN DEFAULT FALSE,
    registration_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP
);

-- 2. time_wallets
CREATE TABLE time_wallets (
    wallet_id SERIAL PRIMARY KEY,
    user_id INT UNIQUE REFERENCES users(user_id) ON DELETE CASCADE,
    credit_balance INT DEFAULT 10,
    credit_limit INT DEFAULT 1000,
    overdraft_limit INT DEFAULT 10,
    lifetime_earned INT DEFAULT 0,
    lifetime_spent INT DEFAULT 0,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 3. skills
CREATE TABLE skills (
    skill_id SERIAL PRIMARY KEY,
    skill_name VARCHAR(100) NOT NULL,
    skill_category VARCHAR(30) NOT NULL,
    description TEXT,
    complexity_score DECIMAL(3, 1),
    estimated_learning_hours INT,
    is_active BOOLEAN DEFAULT TRUE,
    UNIQUE(skill_name, skill_category)
);

-- 4. user_skills
CREATE TABLE user_skills (
    user_skill_id SERIAL PRIMARY KEY,
    user_id INT REFERENCES users(user_id) ON DELETE CASCADE,
    skill_id INT REFERENCES skills(skill_id),
    skill_level VARCHAR(20) NOT NULL,
    experience_hours INT DEFAULT 0,
    years_of_experience DECIMAL(3, 1),
    is_verified BOOLEAN DEFAULT FALSE,
    portfolio_url VARCHAR(255),
    certification_url VARCHAR(255),
    added_date DATE DEFAULT CURRENT_DATE,
    UNIQUE(user_id, skill_id)
);

-- 5. skill_offerings
CREATE TABLE skill_offerings (
    offering_id SERIAL PRIMARY KEY,
    provider_id INT REFERENCES users(user_id) ON DELETE CASCADE,
    skill_id INT REFERENCES skills(skill_id),
    title VARCHAR(200) NOT NULL,
    description TEXT,
    duration_minutes INT NOT NULL,
    service_mode VARCHAR(20) NOT NULL,
    service_radius_km DECIMAL(5, 2),
    max_participants INT DEFAULT 1,
    prerequisites TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    total_bookings INT DEFAULT 0,
    average_rating DECIMAL(3, 2) DEFAULT 0
);

-- 6. availability_slots
CREATE TABLE availability_slots (
    slot_id SERIAL PRIMARY KEY,
    offering_id INT REFERENCES skill_offerings(offering_id) ON DELETE CASCADE,
    day_of_week INT,
    specific_date DATE,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    is_booked BOOLEAN DEFAULT FALSE,
    is_recurring BOOLEAN DEFAULT FALSE,
    UNIQUE(offering_id, day_of_week, start_time)
);

-- 7. service_requests
CREATE TABLE service_requests (
    request_id SERIAL PRIMARY KEY,
    requester_id INT REFERENCES users(user_id) ON DELETE CASCADE,
    skill_category VARCHAR(30) NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    preferred_skill_level VARCHAR(20),
    preferred_date DATE,
    preferred_time_slot TIME,
    service_mode VARCHAR(20),
    max_distance_km DECIMAL(5, 2),
    urgency_score INT DEFAULT 5,
    budget_credits INT,
    status VARCHAR(20) DEFAULT 'OPEN',
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expiry_date TIMESTAMP,
    matched_offering_id INT REFERENCES skill_offerings(offering_id)
);

-- 8. bookings
CREATE TABLE bookings (
    booking_id SERIAL PRIMARY KEY,
    offering_id INT REFERENCES skill_offerings(offering_id),
    requester_id INT REFERENCES users(user_id),
    request_id INT REFERENCES service_requests(request_id),
    booking_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    duration_minutes INT NOT NULL,
    location TEXT,
    meeting_link VARCHAR(255),
    status VARCHAR(20) DEFAULT 'PENDING',
    created_timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    confirmed_timestamp TIMESTAMP,
    UNIQUE(offering_id, booking_date, start_time)
);

-- 9. sessions
CREATE TABLE sessions (
    session_id SERIAL PRIMARY KEY,
    booking_id INT UNIQUE REFERENCES bookings(booking_id),
    provider_id INT REFERENCES users(user_id),
    receiver_id INT REFERENCES users(user_id),
    skill_id INT REFERENCES skills(skill_id),
    scheduled_time TIMESTAMP NOT NULL,
    actual_start_time TIMESTAMP,
    actual_end_time TIMESTAMP,
    duration_minutes INT,
    status VARCHAR(20) DEFAULT 'SCHEDULED',
    session_notes TEXT,
    provider_attended BOOLEAN DEFAULT FALSE,
    receiver_attended BOOLEAN DEFAULT FALSE,
    credits_transferred INT,
    completion_timestamp TIMESTAMP
);

-- 10. transactions
CREATE TABLE transactions (
    transaction_id SERIAL PRIMARY KEY,
    wallet_id INT REFERENCES time_wallets(wallet_id),
    transaction_type VARCHAR(20) NOT NULL,
    amount INT NOT NULL,
    balance_before INT,
    balance_after INT,
    related_session_id INT REFERENCES sessions(session_id),
    related_user_id INT REFERENCES users(user_id),
    description TEXT,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 11. reviews
CREATE TABLE reviews (
    review_id SERIAL PRIMARY KEY,
    session_id INT REFERENCES sessions(session_id),
    reviewer_id INT REFERENCES users(user_id),
    reviewee_id INT REFERENCES users(user_id),
    rating INT NOT NULL CHECK (rating >= 1 AND rating <= 5),
    review_text TEXT,
    skill_quality_rating INT CHECK (skill_quality_rating >= 1 AND skill_quality_rating <= 5),
    punctuality_rating INT CHECK (punctuality_rating >= 1 AND punctuality_rating <= 5),
    communication_rating INT CHECK (communication_rating >= 1 AND communication_rating <= 5),
    would_recommend BOOLEAN,
    is_public BOOLEAN DEFAULT TRUE,
    review_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(session_id, reviewer_id)
);

-- 12. endorsements
CREATE TABLE endorsements (
    endorsement_id SERIAL PRIMARY KEY,
    user_skill_id INT REFERENCES user_skills(user_skill_id) ON DELETE CASCADE,
    endorser_id INT REFERENCES users(user_id),
    comment TEXT,
    endorsement_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_skill_id, endorser_id)
);

-- 13. badges
CREATE TABLE badges (
    badge_id SERIAL PRIMARY KEY,
    badge_name VARCHAR(50) UNIQUE NOT NULL,
    badge_description TEXT,
    badge_icon_url VARCHAR(255),
    criteria_description TEXT,
    min_credits_earned INT,
    min_sessions_completed INT,
    min_avg_rating DECIMAL(3, 2),
    min_endorsements INT
);

-- 14. user_badges
CREATE TABLE user_badges (
    user_badge_id SERIAL PRIMARY KEY,
    user_id INT REFERENCES users(user_id) ON DELETE CASCADE,
    badge_id INT REFERENCES badges(badge_id),
    awarded_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_id, badge_id)
);

-- 15. trust_scores
CREATE TABLE trust_scores (
    score_id SERIAL PRIMARY KEY,
    user_id INT UNIQUE REFERENCES users(user_id) ON DELETE CASCADE,
    overall_score INT DEFAULT 50 CHECK (overall_score >= 0 AND overall_score <= 100),
    completion_rate DECIMAL(5, 2) DEFAULT 0,
    average_rating DECIMAL(3, 2) DEFAULT 0,
    endorsement_count INT DEFAULT 0,
    dispute_count INT DEFAULT 0,
    months_active INT DEFAULT 0,
    last_calculated TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 16. disputes
CREATE TABLE disputes (
    dispute_id SERIAL PRIMARY KEY,
    session_id INT REFERENCES sessions(session_id),
    raised_by INT REFERENCES users(user_id),
    against_user INT REFERENCES users(user_id),
    dispute_type VARCHAR(30),
    description TEXT NOT NULL,
    evidence_url VARCHAR(255),
    status VARCHAR(20) DEFAULT 'RAISED',
    mediator_id INT REFERENCES users(user_id),
    resolution_notes TEXT,
    resolution_action VARCHAR(50),
    raised_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    resolved_date TIMESTAMP
);

-- 17. skill_circles
CREATE TABLE skill_circles (
    circle_id SERIAL PRIMARY KEY,
    circle_name VARCHAR(100) NOT NULL,
    skill_category VARCHAR(30),
    description TEXT,
    creator_id INT REFERENCES users(user_id),
    is_public BOOLEAN DEFAULT TRUE,
    member_count INT DEFAULT 0,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 18. circle_members
CREATE TABLE circle_members (
    membership_id SERIAL PRIMARY KEY,
    circle_id INT REFERENCES skill_circles(circle_id) ON DELETE CASCADE,
    user_id INT REFERENCES users(user_id) ON DELETE CASCADE,
    role VARCHAR(20) DEFAULT 'MEMBER',
    joined_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(circle_id, user_id)
);

-- 19. community_events
CREATE TABLE community_events (
    event_id SERIAL PRIMARY KEY,
    event_name VARCHAR(200) NOT NULL,
    event_type VARCHAR(30),
    skill_category VARCHAR(30),
    description TEXT,
    organizer_id INT REFERENCES users(user_id),
    circle_id INT REFERENCES skill_circles(circle_id),
    event_date DATE NOT NULL,
    start_time TIME,
    end_time TIME,
    duration_minutes INT,
    location TEXT,
    meeting_link VARCHAR(255),
    max_participants INT,
    current_participants INT DEFAULT 0,
    is_free BOOLEAN DEFAULT TRUE,
    credit_cost INT DEFAULT 0,
    status VARCHAR(20) DEFAULT 'UPCOMING',
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 20. event_participants
CREATE TABLE event_participants (
    participation_id SERIAL PRIMARY KEY,
    event_id INT REFERENCES community_events(event_id) ON DELETE CASCADE,
    user_id INT REFERENCES users(user_id) ON DELETE CASCADE,
    registered_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    attended BOOLEAN DEFAULT FALSE,
    feedback TEXT,
    rating INT CHECK (rating >= 1 AND rating <= 5),
    UNIQUE(event_id, user_id)
);

-- 21. discussions
CREATE TABLE discussions (
    discussion_id SERIAL PRIMARY KEY,
    circle_id INT REFERENCES skill_circles(circle_id),
    user_id INT REFERENCES users(user_id),
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    skill_category VARCHAR(30),
    tags TEXT[],
    view_count INT DEFAULT 0,
    like_count INT DEFAULT 0,
    reply_count INT DEFAULT 0,
    is_pinned BOOLEAN DEFAULT FALSE,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_activity TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 22. success_stories
CREATE TABLE success_stories (
    story_id SERIAL PRIMARY KEY,
    user_id INT REFERENCES users(user_id),
    title VARCHAR(200) NOT NULL,
    story_text TEXT NOT NULL,
    skill_learned VARCHAR(100),
    hours_invested INT,
    outcome TEXT,
    photo_url VARCHAR(255),
    is_featured BOOLEAN DEFAULT FALSE,
    like_count INT DEFAULT 0,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 23. notifications
CREATE TABLE notifications (
    notification_id SERIAL PRIMARY KEY,
    user_id INT REFERENCES users(user_id) ON DELETE CASCADE,
    notification_type VARCHAR(30),
    title VARCHAR(200),
    message TEXT,
    related_entity_type VARCHAR(30),
    related_entity_id INT,
    is_read BOOLEAN DEFAULT FALSE,
    created_timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 24. user_analytics
CREATE TABLE user_analytics (
    analytics_id SERIAL PRIMARY KEY,
    user_id INT UNIQUE REFERENCES users(user_id) ON DELETE CASCADE,
    total_sessions_as_provider INT DEFAULT 0,
    total_sessions_as_receiver INT DEFAULT 0,
    total_credits_earned INT DEFAULT 0,
    total_credits_spent INT DEFAULT 0,
    total_hours_taught INT DEFAULT 0,
    total_hours_learned INT DEFAULT 0,
    avg_rating_received DECIMAL(3, 2) DEFAULT 0,
    avg_rating_given DECIMAL(3, 2) DEFAULT 0,
    completion_rate DECIMAL(5, 2) DEFAULT 0,
    no_show_count INT DEFAULT 0,
    last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 25. skill_analytics
CREATE TABLE skill_analytics (
    skill_analytics_id SERIAL PRIMARY KEY,
    skill_id INT UNIQUE REFERENCES skills(skill_id),
    total_offerings INT DEFAULT 0,
    total_requests INT DEFAULT 0,
    total_sessions INT DEFAULT 0,
    avg_session_rating DECIMAL(3, 2) DEFAULT 0,
    demand_score DECIMAL(5, 2) DEFAULT 0,
    supply_score DECIMAL(5, 2) DEFAULT 0,
    last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 26. system_settings
CREATE TABLE system_settings (
    setting_id SERIAL PRIMARY KEY,
    setting_key VARCHAR(50) UNIQUE NOT NULL,
    setting_value TEXT,
    description TEXT,
    last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =============================================
-- Default data
-- =============================================

INSERT INTO system_settings (setting_key, setting_value, description) VALUES
('INITIAL_CREDITS', '10', 'Welcome bonus credits for new users'),
('MAX_CREDIT_LIMIT', '1000', 'Maximum credits a user can hold'),
('OVERDRAFT_LIMIT', '10', 'Credits a user can go negative'),
('SESSION_CANCELLATION_HOURS', '24', 'Hours before session to cancel without penalty'),
('MIN_SESSION_DURATION', '30', 'Minimum session duration in minutes'),
('MAX_SESSION_DURATION', '480', 'Maximum session duration in minutes');

-- Default badges
INSERT INTO badges (badge_name, badge_description, criteria_description, min_credits_earned, min_sessions_completed, min_avg_rating, min_endorsements) VALUES
('Newcomer', 'Welcome to SkillSwap!', 'Awarded on registration', 0, 0, 0, 0),
('First Session', 'Completed your first session', 'Complete 1 session', 0, 1, 0, 0),
('Rising Star', 'Earned 50+ credits', 'Earn at least 50 credits', 50, 5, 3.5, 0),
('Trusted Member', 'Highly rated provider', 'Maintain 4.0+ rating with 10+ sessions', 100, 10, 4.0, 3),
('Expert', 'Recognized expert', 'Expert-level contributions', 250, 25, 4.5, 10),
('Master', 'Master-level contributor', 'Top-tier provider', 500, 50, 4.8, 25),
('Community Builder', 'Active in community', 'Created a skill circle', 0, 0, 0, 0),
('Mentor', 'Taught 100+ hours', 'Provide 100+ hours of teaching', 100, 0, 4.0, 5);

-- Default skills
INSERT INTO skills (skill_name, skill_category, description, complexity_score, estimated_learning_hours) VALUES
('Java Programming', 'TECHNOLOGY', 'Core Java and OOP concepts', 7.0, 500),
('Python Programming', 'TECHNOLOGY', 'Python scripting and automation', 5.0, 300),
('Web Development', 'TECHNOLOGY', 'HTML, CSS, JavaScript', 6.0, 400),
('Painting', 'ARTS', 'Watercolor and acrylic painting', 5.0, 200),
('Guitar', 'ARTS', 'Acoustic and electric guitar', 6.0, 350),
('Photography', 'ARTS', 'Digital photography and editing', 4.0, 150),
('Mathematics', 'EDUCATION', 'Algebra, calculus, statistics', 8.0, 600),
('Science Tutoring', 'EDUCATION', 'Physics, chemistry, biology', 7.0, 500),
('Language Teaching', 'EDUCATION', 'English, Spanish, French', 4.0, 300),
('Yoga', 'HEALTH', 'Hatha and Vinyasa yoga', 3.0, 100),
('Fitness Training', 'HEALTH', 'Strength and cardio training', 4.0, 150),
('Nutrition Planning', 'HEALTH', 'Meal planning and diet advice', 5.0, 200),
('Tax Preparation', 'FINANCE', 'Personal and small business taxes', 6.0, 250),
('Financial Planning', 'FINANCE', 'Budgeting and investing basics', 7.0, 400),
('Cooking', 'SERVICES', 'Home cooking and baking', 3.0, 100),
('Gardening', 'SERVICES', 'Home gardening and landscaping', 3.0, 80),
('Home Repair', 'SERVICES', 'Basic plumbing, electrical, carpentry', 5.0, 200),
('Pet Care', 'SERVICES', 'Dog training and pet grooming', 3.0, 100);

-- Indexes
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_city ON users(city);
CREATE INDEX idx_user_skills_user ON user_skills(user_id);
CREATE INDEX idx_user_skills_skill ON user_skills(skill_id);
CREATE INDEX idx_offerings_provider ON skill_offerings(provider_id);
CREATE INDEX idx_offerings_skill ON skill_offerings(skill_id);
CREATE INDEX idx_requests_requester ON service_requests(requester_id);
CREATE INDEX idx_requests_status ON service_requests(status);
CREATE INDEX idx_bookings_offering ON bookings(offering_id);
CREATE INDEX idx_bookings_requester ON bookings(requester_id);
CREATE INDEX idx_sessions_provider ON sessions(provider_id);
CREATE INDEX idx_sessions_receiver ON sessions(receiver_id);
CREATE INDEX idx_sessions_status ON sessions(status);
CREATE INDEX idx_transactions_wallet ON transactions(wallet_id);
CREATE INDEX idx_reviews_session ON reviews(session_id);
CREATE INDEX idx_disputes_session ON disputes(session_id);
CREATE INDEX idx_notifications_user ON notifications(user_id);
