//
//  UserSession.swift
//  KeeCustomPlayer
//
//  Created by Ahmed Qazzaz on 05/03/2023.
//

import Foundation


public struct UserSession {
    var userID : String
    var profileID : String
    var token : String = ""
    
    static var debuging = UserSession(userID: "0", profileID: "-1", token: "")
}

/// Old name, kept so host code that used it still compiles.
@available(*, deprecated, renamed: "UserSession")
public typealias KeeUser = UserSession
