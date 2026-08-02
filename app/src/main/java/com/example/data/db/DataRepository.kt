package com.example.data.db

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class DataRepository(private val db: AppDatabase) {
    val storyDao = db.storyDao()
    val userInteractionDao = db.userInteractionDao()

    val allStories: Flow<List<StoryEntity>> = storyDao.getAllStories()
    val allTags: Flow<List<String>> = storyDao.getAllTags()
    val userInteractions: Flow<List<UserInteractionEntity>> = userInteractionDao.getAllInteractions()

    suspend fun checkAndSeedInitialData() {
        if (storyDao.getCount() == 0) {
            val initialStories = listOf(
                // Deck 1: #Bramayugam
                StoryEntity(
                    tag = "#Bramayugam",
                    category = "Movie",
                    segmentIndex = 0,
                    slideType = SlideType.STORY.name,
                    headline = "Bramayugam Box Office Mania: Dark Fantasy Thriller Sets Worldwide Indian Cinema Record",
                    summary = "Mammootty's gothic thriller Bramayugam crosses ₹85 Crores milestone globally with sold-out shows across continents.",
                    fullArticle = "Mammootty's latest dark fantasy thriller 'Bramayugam', directed by Rahul Sadasivan, has captivated audiences globally. Shot entirely in stunning monochrome (black and white), the film offers an uncanny blend of folklore, power dynamics, and eerie suspense.\n\nCinematographer Shehnad Jalal's monochrome framing coupled with Christo Xavier's atmospheric background score creates a chilling cinematic experience rarely witnessed in mainstream Indian cinema.\n\nTrade analysts report record-breaking footfalls in international markets including UK, North America, and the Gulf region.",
                    mediaDrawableName = "img_bramayugam_1785687813987",
                    likesCount = 2410,
                    dislikesCount = 38,
                    audioSummaryText = "Bramayugam starring Mammootty breaks global box office records with over 85 Crore rupees worldwide earnings."
                ),
                StoryEntity(
                    tag = "#Bramayugam",
                    category = "Movie Ratings",
                    segmentIndex = 1,
                    slideType = SlideType.MOVIE_RATING.name,
                    headline = "Bramayugam Quick Critique",
                    summary = "Unmissable masterpiece of psychological tension.",
                    fullArticle = "A masterclass in gothic storytelling. Mammootty delivers a terrifyingly nuanced performance as Kodumon Potti. The atmospheric black-and-white cinematography and authentic folklore roots elevate this into a timeless Indian horror milestone.",
                    movieTitle = "Bramayugam (2024)",
                    movieGenres = "Dark Fantasy • Psychological Thriller • Folklore",
                    starRating = 4.8f,
                    maxRating = 5.0f,
                    quickTake = "A masterclass in gothic horror and psychological tension with an iconic performance by Mammootty.",
                    likesCount = 3120,
                    dislikesCount = 12
                ),
                StoryEntity(
                    tag = "#Bramayugam",
                    category = "Poll",
                    segmentIndex = 2,
                    slideType = SlideType.POLL.name,
                    headline = "Audience Consensus Poll",
                    summary = "Did Bramayugam re-define Indian dark fantasy cinema?",
                    pollQuestion = "How would you rate Bramayugam's monochrome visual style?",
                    pollOptionsCsv = "Revolutionary Masterpiece|Very Atmospheric|Prefer Color Films",
                    pollVotesCsv = "14200|3800|940",
                    totalVotesCount = 18940,
                    likesCount = 1840,
                    dislikesCount = 22
                ),

                // Deck 2: #IPL2026
                StoryEntity(
                    tag = "#IPL2026",
                    category = "Sports",
                    segmentIndex = 0,
                    slideType = SlideType.STORY.name,
                    headline = "IPL 2026 Mega Auction: Uncapped Fast Bowler Fetches Record ₹18.5 Crore Bid",
                    summary = "Night match fever strikes as franchises engage in intense bidding wars for young speedsters ahead of the 2026 season.",
                    fullArticle = "The Indian Premier League 2026 auction witnessed jaw-dropping bids with franchises prioritizing express pace and versatile all-rounders.\n\n19-year-old speedster Rajat Sharma became the highest-paid uncapped player in IPL history after a dramatic bidding duel between Mumbai and Chennai.\n\nCaptains and coaches expressed confidence that the upcoming season will see higher scoring rates and innovative tactical Impact Player strategies.",
                    mediaDrawableName = "img_ipl_1785688025765",
                    likesCount = 5900,
                    dislikesCount = 110,
                    audioSummaryText = "Uncapped fast bowler fetches 18.5 Crore rupees in high stakes IPL 2026 auction."
                ),
                StoryEntity(
                    tag = "#IPL2026",
                    category = "Poll",
                    segmentIndex = 1,
                    slideType = SlideType.POLL.name,
                    headline = "Fan Favorites Battle",
                    summary = "Which team has the strongest squad for IPL 2026?",
                    pollQuestion = "Who is your favorite to win the IPL 2026 trophy?",
                    pollOptionsCsv = "Chennai Kings|Mumbai Indians|Royal Challengers|Kolkata Knights",
                    pollVotesCsv = "18400|16200|12100|8900",
                    totalVotesCount = 55600,
                    likesCount = 4200,
                    dislikesCount = 85
                ),
                StoryEntity(
                    tag = "#IPL2026",
                    category = "Sports",
                    segmentIndex = 2,
                    slideType = SlideType.STORY.name,
                    headline = "Smart Ball Technology & AI DRS Introduced for IPL 2026 Matches",
                    summary = "BCCI introduces real-time microchip smart balls to track spin, speed, and seam movement instantly.",
                    fullArticle = "In a giant leap for cricket technology, IPL 2026 will integrate micro-sensor smart balls during all night games. Fans will get real-time graphics showing exact revolutions per minute (RPM) and seam orientation during deliveries.",
                    mediaDrawableName = "img_ipl_1785688025765",
                    likesCount = 3100,
                    dislikesCount = 40
                ),

                // Deck 3: #CinemaUpdates
                StoryEntity(
                    tag = "#CinemaUpdates",
                    category = "Movie",
                    segmentIndex = 0,
                    slideType = SlideType.STORY.name,
                    headline = "Oscars 2026 Nominations: Indian Cinema Makes History in 3 Main Categories",
                    summary = "Glamorous red carpet celebrations as Indian director and music composer secure prime Academy nominations.",
                    fullArticle = "Indian cinema achieved another monumental milestone as three major Indian productions earned Oscar nominations for Best International Feature, Original Score, and Visual Effects.\n\nThe global film community celebrated the unprecedented representation on the world stage, with premieres receiving standing ovations at festival galas.",
                    mediaDrawableName = "img_cinema_1785688044783",
                    likesCount = 8400,
                    dislikesCount = 35,
                    audioSummaryText = "Indian cinema earns historic 3 Oscar nominations at the 2026 Academy Awards."
                ),
                StoryEntity(
                    tag = "#CinemaUpdates",
                    category = "Movie Ratings",
                    segmentIndex = 1,
                    slideType = SlideType.MOVIE_RATING.name,
                    headline = "Leo 2: The Action Sequel Review",
                    summary = "Relentless action spectacle in LCU universe.",
                    fullArticle = "Lokesh Kanagaraj delivers an adrenaline-fueled sequel that expands the cinematic universe with breathtaking choreography and mass appeal.",
                    movieTitle = "Leo 2: Bloodline",
                    movieGenres = "High-Octane Action • Crime Drama",
                    starRating = 4.5f,
                    maxRating = 5.0f,
                    quickTake = "Relentless action pacing, stellar background score, and a thrilling third-act cameo setup.",
                    likesCount = 6700,
                    dislikesCount = 92
                ),

                // Deck 4: #OTTRelease
                StoryEntity(
                    tag = "#OTTRelease",
                    category = "OTT",
                    segmentIndex = 0,
                    slideType = SlideType.STORY.name,
                    headline = "Weekend Binge Watch Guide: Top 5 Thrillers Streaming This Week",
                    summary = "From high-stakes cyber heists to mystery detective sagas, here are the top OTT recommendations.",
                    fullArticle = "Looking for your next binge session? Netflix, Prime Video, and Hotstar have dropped five high-profile web series this weekend featuring star-studded casts and edge-of-your-seat plot twists.",
                    mediaDrawableName = "img_cinema_1785688044783",
                    likesCount = 1920,
                    dislikesCount = 15
                ),
                StoryEntity(
                    tag = "#OTTRelease",
                    category = "Poll",
                    segmentIndex = 1,
                    slideType = SlideType.POLL.name,
                    headline = "Streaming Platform Poll",
                    summary = "Which platform has the best original content in 2026?",
                    pollQuestion = "Your go-to OTT app for weekend watching?",
                    pollOptionsCsv = "Netflix|Prime Video|Disney+ Hotstar|SonyLIV",
                    pollVotesCsv = "9200|7400|6100|3200",
                    totalVotesCount = 25900,
                    likesCount = 1450,
                    dislikesCount = 18
                )
            )
            storyDao.insertAll(initialStories)
        }
    }

    suspend fun toggleLike(storyId: Long) {
        val current = userInteractionDao.getInteraction(storyId).first()
        val newLiked = !(current?.isLiked ?: false)
        val newDisliked = false
        userInteractionDao.insertOrUpdate(
            UserInteractionEntity(
                storyId = storyId,
                isLiked = newLiked,
                isDisliked = newDisliked,
                selectedPollOptionIndex = current?.selectedPollOptionIndex ?: -1,
                isBookmarked = current?.isBookmarked ?: false
            )
        )
        val delta = if (newLiked) 1 else -1
        storyDao.updateLikes(storyId, delta)
    }

    suspend fun toggleDislike(storyId: Long) {
        val current = userInteractionDao.getInteraction(storyId).first()
        val newDisliked = !(current?.isDisliked ?: false)
        val newLiked = false
        userInteractionDao.insertOrUpdate(
            UserInteractionEntity(
                storyId = storyId,
                isLiked = newLiked,
                isDisliked = newDisliked,
                selectedPollOptionIndex = current?.selectedPollOptionIndex ?: -1,
                isBookmarked = current?.isBookmarked ?: false
            )
        )
        val delta = if (newDisliked) 1 else -1
        storyDao.updateDislikes(storyId, delta)
    }

    suspend fun submitPollVote(storyId: Long, story: StoryEntity, selectedOptionIndex: Int) {
        val current = userInteractionDao.getInteraction(storyId).first()
        if (current?.selectedPollOptionIndex != null && current.selectedPollOptionIndex >= 0) {
            return // Already voted
        }
        userInteractionDao.insertOrUpdate(
            UserInteractionEntity(
                storyId = storyId,
                isLiked = current?.isLiked ?: false,
                isDisliked = current?.isDisliked ?: false,
                selectedPollOptionIndex = selectedOptionIndex,
                isBookmarked = current?.isBookmarked ?: false
            )
        )

        // Parse CSV votes, increment selected option, and rejoin
        val votes = story.pollVotesCsv.split("|").map { it.toIntOrNull() ?: 0 }.toMutableList()
        if (selectedOptionIndex in votes.indices) {
            votes[selectedOptionIndex] += 1
            val newVotesCsv = votes.joinToString("|")
            storyDao.updatePollVotes(storyId, newVotesCsv)
        }
    }

    suspend fun saveTagProgress(tag: String, segmentIndex: Int) {
        userInteractionDao.saveTagProgress(TagProgressEntity(tag, segmentIndex))
    }

    suspend fun getSavedTagProgress(tag: String): Int {
        return userInteractionDao.getTagProgress(tag)?.lastSegmentIndex ?: 0
    }
}
