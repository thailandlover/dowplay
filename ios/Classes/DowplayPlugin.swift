import Flutter
import UIKit

public class DowplayPlugin: NSObject, FlutterPlugin {
    
        /// The view controller to present the player over.
    ///
    /// 🔴 Computed, not stored. It used to be a stored property force-unwrapping
    /// `UIApplication.shared.delegate?.window??.rootViewController`, which runs
    /// the moment the plugin is created - during launch. Under the UIScene
    /// lifecycle the window belongs to the scene, not to the app delegate, so
    /// that read is nil and the `!` terminates the process before the app draws
    /// anything. Resolving it here defers the lookup to the moment a player is
    /// actually opened, which is the only moment it is needed.
    private var flutterViewController: UIViewController? {
        UIApplication.shared.connectedScenes
            .compactMap { $0 as? UIWindowScene }
            .flatMap { $0.windows }
            .first { $0.isKeyWindow }?
            .rootViewController
    }

    public static func register(with registrar: FlutterPluginRegistrar) {
        let channel = FlutterMethodChannel(name: "dowplay", binaryMessenger: registrar.messenger())
        let instance = DowplayPlugin()
        registrar.addMethodCallDelegate(instance, channel: channel)
    }
    
    public func handle(_ call: FlutterMethodCall, result: @escaping FlutterResult) {
        switch(call.method){
        case "play_episode":
            self.playItem(call: call, result: result)
            break;		
        case "play_movie":
            self.playStandaloneItem(call: call, result: result)
            break;
        case "config_downloader":
            configDownloader(call: call, result: result);
        case "get_download_movie":
            getDownloadStandaloneItem(call: call, result: result)
        case "get_download_episode":
            getDownloadItem(call: call, result: result)
        case "get_downloads_list":
            getDownloadsList(call: call, result: result)
        case "start_download_movie":
            startDownloadStandaloneItem(call: call, result: result)
        case "start_download_episode":
            startDownloadItem(call: call, result: result)
        case "pause_download":
            pauseDownload(call: call, result: result)
        case "resume_download":
            resumeDownload(call: call, result: result)
        case "cancel_download":
            cancelDownload(call: call, result: result)
        case "tvshow_seasons_downloads_list":
            itemCollectionItemGroupsDownloadList(call:call,result:result)
        case "season_episodes_downloads_list":
            itemGroupItemsDownloadList(call:call,result:result)
        default:
            print("method wasn't found : ",call.method);
            result(false)
        }
    }
    
    func playItem(call: FlutterMethodCall,result: @escaping FlutterResult){
        guard let args = call.arguments else {
            print("iOS got no arguments in method: (\(call.method))"); return result(false)
        }
        if let myArgs = args as? [String: Any],
           let media_type : String = myArgs["media_type"] as? String,
           let user_id : String = myArgs["user_id"] as? String,
           let profile_id : String = myArgs["profile_id"] as? String,
           let token : String = myArgs["token"] as? String,
           let api_base_url : String = myArgs["api_base_url"] as? String,
           let media_group : [String:Any] = myArgs["media_group"] as? [String:Any],
           let info : [String:Any] = myArgs["info"] as? [String:Any],
           let start_at : Float = myArgs["start_at"] as? Float,
           let lang : String = myArgs["lang"] as? String {
            Task {
                let userSession = UserSession(userID: user_id, profileID: profile_id,token: token)
                let hostAppSettings = HostAppSettings(userSession:userSession, lang: lang,baseURL: api_base_url,apiVersion: 4,baseType: "mobile",baseVersion: "v4",acceptType: "ios")
                let mediaType : MediaManager.MediaType = media_type == "movie" ? .movie : .series
                let itemsIds: [String:Any] = media_group["items_ids"] as! [String : Any]
                let itemEntries: [[String:Any]] = media_group["episodes"] as! [[String:Any]]
                let playingId: Int = info["id"] as! Int
                var media : [Media] = []
                let _ : [String:Any] = media_group["tv_show"] as! [String:Any]
                let season : [String:Any] = media_group["season"] as! [String:Any]
                let seasonNumber:Any = season["season_number"]!
                
                let itemCollection :[String:Any]  = media_group["tv_show"]  as! [String : Any]
                let itemCollectionTitle:Any = itemCollection["title"]!
                var playingIndex:Int = 0;
                for (index, itemEntry) in itemEntries.enumerated() {
                    let mediaId = String(itemEntry["id"] as! Int);
                    let mediaGroup : MediaGroup = MediaGroup(showId: itemsIds["tv_show_id"] as! String, seasonId: itemsIds["season_id"] as! String, episodeId: mediaId,seasonName: "Season \(seasonNumber)",showName: itemCollectionTitle as! String ,data: media_group)
                    let watching : [String:Any]? = itemEntry["watching"] as? [String : Any]
                    var startAt:Float = 0.0
                    if(watching != nil) {
                        startAt = Float(watching?["current_time"] as! String)!
                    }
                    if(playingId == itemEntry["id"] as! Int){
                        playingIndex = index
                        startAt = start_at
                    }
                    let downloadUrl:String? = itemEntry["download_url"] as? String ?? nil
                    let mediaItem = Media(title: itemEntry["title"] as! String,subTitle: season["title"] as? String, urlToPlay: itemEntry["media_url"] as! String,downloadURL: downloadUrl ,remoteId: mediaId,type: mediaType, startAt: startAt,mediaGroup: mediaGroup,info: itemEntry)
                    media.append(mediaItem)
                    
                }
                guard let controller = flutterViewController else {
                    result(false)
                    return
                }
                let playerResult : [[String:Any]] = await MediaManager.default.openMediaPlayer(usingMediaList: media, playMediaIndex: playingIndex, usingSettings: hostAppSettings, forViewController: controller, myArgs: args as? [String : Any], myMediaGroup: media_group, myInfo: info)

                 result(playerResult)

            }
        } else {
            print("iOS could not extract flutter arguments in method: (playEpisode)")
            result(false)
        }
    }
    
    func playStandaloneItem(call: FlutterMethodCall,result: @escaping FlutterResult){
        guard let args = call.arguments else {
            print("iOS got no arguments in method: (\(call.method))"); return result(false)
        }
        if let myArgs = args as? [String: Any],
           let title : String = myArgs["title"] as? String,
           let sub_title : String = myArgs["sub_title"] as? String,
           let url : String = myArgs["url"] as? String,
           let media_id : String = myArgs["media_id"] as? String,
           let media_type : String = myArgs["media_type"] as? String,
           let user_id : String = myArgs["user_id"] as? String,
           let profile_id : String = myArgs["profile_id"] as? String,
           let token : String = myArgs["token"] as? String,
           let api_base_url : String = myArgs["api_base_url"] as? String,
           let start_at : Float = myArgs["start_at"] as? Float,
           let info : [String:Any] = myArgs["info"] as? [String:Any],
           let lang : String = myArgs["lang"] as? String {
            Task {
                let userSession = UserSession(userID: user_id, profileID: profile_id,token: token)
                let hostAppSettings = HostAppSettings(userSession:userSession, lang: lang,baseURL: api_base_url,apiVersion: 4,baseType: "mobile",baseVersion: "v4",acceptType: "ios")
                let mediaType : MediaManager.MediaType = media_type == "movie" ? .movie : .series
                
                let downloadUrl:String? = info["download_url"] as? String ?? nil
                
                var media : [Media] = []
                
                    let mediaItem = Media(title: title,subTitle: sub_title, urlToPlay: url,downloadURL:downloadUrl,remoteId: media_id,type: mediaType, startAt: start_at,info: myArgs)
                media.append(mediaItem)
                
                guard let controller = flutterViewController else {
                    result(false)
                    return
                }
                let playerResult : [[String:Any]] = await MediaManager.default.openMediaPlayer(usingMediaList: media, usingSettings: hostAppSettings, forViewController: controller)
                result(playerResult)
            }
           
            
        } else {
            print("iOS could not extract flutter arguments in method: (playMovie)")
            result(false)
        }
    }
    
    func getDownloadsList(call: FlutterMethodCall,result: @escaping FlutterResult){
        let downloadsList : [[String : Any]] = DownloadManager.shared.getAllMediaDecoded()
        result(downloadsList)
    }
    
    func getDownloadStandaloneItem(call: FlutterMethodCall,result: @escaping FlutterResult){
        guard let args = call.arguments else {
            print("iOS got no arguments in method: (\(call.method))"); return result(false)
        }
        if let myArgs = args as? [String: Any],
           let media_id : String = myArgs["media_id"] as? String {
            let results: DownloadedMedia? = DownloadManager.shared.getDownloadedStandaloneItem(media_id)
            
            if(results != nil){
                result([results?.getObjectAsJSONDictionary()])
            } else {
                result([])
            }
        } else {
            print("iOS could not extract flutter arguments in method: (getDownloadMovie)")
            result(false)
        }
    }
    
    func getDownloadItem(call: FlutterMethodCall,result: @escaping FlutterResult){
        guard let args = call.arguments else {
            print("iOS got no arguments in method: (\(call.method))"); return result(false)
        }
        if let myArgs = args as? [String: Any],
           let media_id : String = myArgs["media_id"] as? String,
           let item_collection_id : String = myArgs["tvshow_id"] as? String,
           let item_group_id : String = myArgs["season_id"] as? String{
            let results: DownloadedMedia? = DownloadManager.shared.getDownloadedItem(media_id, itemGroupId: item_group_id, itemCollectionId: item_collection_id)
            if(results != nil){
                result([results?.getObjectAsJSONDictionary()])
            } else {
                result([])
            }
        } else {
            print("iOS could not extract flutter arguments in method: (getDownloadEpisode)")
            result(false)
        }
    }
    
    
    
    func configDownloader(call: FlutterMethodCall,result: @escaping FlutterResult){
        guard let args = call.arguments else {
            print("iOS got no arguments in method: (\(call.method))"); return result(false)
        }
        if let myArgs = args as? [String: Any],
           let user_id : String = myArgs["user_id"] as? String,
           let profile_id : String = myArgs["profile_id"] as? String,
           let access_token : String = myArgs["access_token"] as? String,
           let lang : String = myArgs["lang"] as? String {
            let userSession = UserSession(userID: user_id, profileID: profile_id,token: access_token)
            let hostAppSettings = HostAppSettings(userSession:userSession, lang: lang)
            
            DownloadManager.shared.config(useSettings: hostAppSettings)
            result(true)
        } else {
            print("iOS could not extract flutter arguments in method: (configDownloader)")
            result(false)
        }
    }
    
    func itemCollectionItemGroupsDownloadList(call: FlutterMethodCall,result: @escaping FlutterResult){
        guard let args = call.arguments else {
            print("iOS got no arguments in method: (\(call.method))"); return result(false)
        }
        if let myArgs = args as? [String: Any],
           let tvShowId : String = myArgs["tvshow_id"] as? String {
            let downloadsList : [[String : Any]] = DownloadManager.shared.getAllItemGroupsDecoded(forItemCollection: tvShowId)
            result(downloadsList)
        } else {
            print("iOS could not extract flutter arguments in method: (tvShowSeasonsDownloadList)")
            result(false)
        }
    }

    func itemGroupItemsDownloadList(call: FlutterMethodCall,result: @escaping FlutterResult){
        guard let args = call.arguments else {
            print("iOS got no arguments in method: (\(call.method))"); return result(false)
        }
        if let myArgs = args as? [String: Any],
           let tvShowId : String = myArgs["tvshow_id"] as? String,
           let seasonId : String = myArgs["season_id"] as? String{
            let downloadsList : [[String : Any]] = DownloadManager.shared.getAllItemsDecoded(forItemGroup: seasonId, atItemCollectionID: tvShowId)
            result(downloadsList)
        } else {
            print("iOS could not extract flutter arguments in method: (seasonEpisodesDownloadList)")
            result(false)
        }
    }
    
    func startDownloadStandaloneItem(call: FlutterMethodCall,result: @escaping FlutterResult){
        guard let args = call.arguments else {
            print("iOS got no arguments in method: (\(call.method))"); return result(false)
        }
        if let myArgs = args as? [String: Any]
        {
            let url : URL = URL(string: myArgs["url"] as! String)!
            let mediaId: Int = Int(myArgs["media_id"] as! String)!
            let title : String = myArgs["title"] as! String

            DownloadManager.shared.startDownload(url: url, forMediaId: mediaId,mediaName: title, type: .movie,mediaGroup: nil, object:myArgs)
            let downloadsList : [[String : Any]] = DownloadManager.shared.getAllMediaDecoded()
            
            result(downloadsList)
        } else {
            print("iOS could not extract flutter arguments in method: (startDownload)")
            result(false)
        }
        
    }
    
    func startDownloadItem(call: FlutterMethodCall,result: @escaping FlutterResult){
        guard let args = call.arguments else {
            print("iOS got no arguments in method: (\(call.method))"); return result(false)
        }
        if let myArgs = args as? [String: Any]{
            
            let info : [String:Any] = (myArgs["info"] as? [String:Any])!
            let media_group : [String:Any] = (myArgs["media_group"] as? [String:Any])!
            
            let mediaId = String(info["id"] as! Int);
            let url : URL = URL(string: info["download_url"] as! String)!
            
            
            let itemsIds: [String:Any] = media_group["items_ids"] as! [String : Any]
            let season :[String:Any]  = media_group["season"]  as! [String : Any]
            let seasonNumber:Any = season["season_number"]!
            
            let itemCollection :[String:Any]  = media_group["tv_show"]  as! [String : Any]
            let itemCollectionTitle:Any = itemCollection["title"]!
            
            let mediaGroup : MediaGroup = MediaGroup(showId: itemsIds["tv_show_id"] as! String, seasonId: itemsIds["season_id"] as! String, episodeId: mediaId,seasonName: "Season \(seasonNumber)",showName: itemCollectionTitle as! String ,data: media_group)
            
            DownloadManager.shared.startDownload(url: url, forMediaId: Int(mediaId )!,mediaName: info["title"] as! String, type: .series,mediaGroup: mediaGroup, object:myArgs)
            
            let downloadsList : [[String : Any]] = DownloadManager.shared.getAllMediaDecoded()
            
            result(downloadsList)
        } else {
            print("iOS could not extract flutter arguments in method: (startDownload)")
            result(false)
        }
        
    }
    
    func pauseDownload(call: FlutterMethodCall,result: @escaping FlutterResult){
        guard let args = call.arguments else {
            print("iOS got no arguments in method: (\(call.method))"); return result(false)
        }
        if let myArgs = args as? [String: Any],
           let media_type : String = myArgs["mediaType"] as? String,
           let media_id : String = myArgs["mediaId"] as? String {
            DownloadManager.shared.pauseDownload(forMediaId: media_id, ofType: media_type == "movie" ? .movie : .series)
            let downloadsList : [[String : Any]] = DownloadManager.shared.getAllMediaDecoded()
            result(downloadsList)
        } else {
            print("iOS could not extract flutter arguments in method: (pauseDownload)")
            result(false)
        }
    }
    
    func resumeDownload(call: FlutterMethodCall,result: @escaping FlutterResult){
        guard let args = call.arguments else {
            print("iOS got no arguments in method: (\(call.method))"); return result(false)
        }
        if let myArgs = args as? [String: Any],
           let media_type : String = myArgs["mediaType"] as? String,
           let media_id : String = myArgs["mediaId"] as? String {
            DownloadManager.shared.resumeDownload(forMediaId: media_id, ofType: media_type == "movie" ? .movie : .series)
            let downloadsList : [[String : Any]] = DownloadManager.shared.getAllMediaDecoded()
            result(downloadsList)
        } else {
            print("iOS could not extract flutter arguments in method: (resumeDownload)")
            result(false)
        }
    }
    
    func cancelDownload(call: FlutterMethodCall,result: @escaping FlutterResult){
        guard let args = call.arguments else {
            print("iOS got no arguments in method: (\(call.method))"); return result(false)
        }
        if let myArgs = args as? [String: Any],
           let media_type : String = myArgs["mediaType"] as? String,
           let media_id : String = myArgs["mediaId"] as? String {
            if(media_type == "movie"){
                // A movie has no show or season, so tvshowId / seasonId may be null here.
                DownloadManager.shared.cancelMedia(withMediaId: media_id, forType: .movie)
            } else if let itemCollectionId : String = myArgs["tvshowId"] as? String,
                      let seasonId : String = myArgs["seasonId"] as? String {
                DownloadManager.shared.cancelMedia(withMediaId: media_id,seasonId: seasonId,showId: itemCollectionId, forType: .series)
            } else {
                print("iOS could not extract flutter arguments in method: (cancelDownload)")
                result(false)
                return
            }
            
            let downloadsList : [[String : Any]] = DownloadManager.shared.getAllMediaDecoded()
            result(downloadsList)
        } else {
            print("iOS could not extract flutter arguments in method: (cancelDownload)")
            result(false)
        }
    }
    
    
}
