package***REMOVED***ru.artref.bot;

public***REMOVED***class***REMOVED***BotConfig***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED***public***REMOVED***static***REMOVED***final***REMOVED***String***REMOVED***BOT_USERNAME***REMOVED***=***REMOVED***System.getenv().getOrDefault("BOT_USERNAME",***REMOVED***"ArtRefBot");
***REMOVED******REMOVED******REMOVED******REMOVED***public***REMOVED***static***REMOVED***final***REMOVED***String***REMOVED***BOT_TOKEN***REMOVED***=***REMOVED***System.getenv("BOT_TOKEN");
***REMOVED******REMOVED******REMOVED******REMOVED***public***REMOVED***static***REMOVED***final***REMOVED***String***REMOVED***POLLINATIONS_API_KEY***REMOVED***=***REMOVED***System.getenv("POLLINATIONS_API_KEY");
***REMOVED******REMOVED******REMOVED******REMOVED***public***REMOVED***static***REMOVED***final***REMOVED***String***REMOVED***STORAGE_PATH***REMOVED***=***REMOVED***System.getenv().getOrDefault("STORAGE_PATH",***REMOVED***"./secure_refs");
}