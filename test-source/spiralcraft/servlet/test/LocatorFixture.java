//
// Copyright (c) 2026 Michael Toth
// Spiralcraft Inc., All Rights Reserved
//
// This package is part of the Spiralcraft project and is licensed under
// a multiple-license framework.
//
// You may not use this file except in compliance with the terms found in the
// SPIRALCRAFT-LICENSE.txt file at the top of this distribution, or available
// at http://www.spiralcraft.org/licensing/SPIRALCRAFT-LICENSE.txt.
//
// Unless otherwise agreed to in writing, this software is distributed on an
// "AS IS" basis, WITHOUT WARRANTY OF ANY KIND, either express or implied.
//
package spiralcraft.servlet.test;

import java.lang.reflect.Proxy;

import javax.servlet.http.HttpServletRequest;

import spiralcraft.servlet.PublicLocator;

/**
 * <p>Builds links with a PublicLocator for a stub request, for the
 *   assertions of PublicLocatorTest.assy.xml.
 * </p>
 */
public class LocatorFixture
{

  /**
   * <p>standardLink for a request to req.example.com.
   * </p>
   *
   * @param standardPort the locator's standard port, or 0 for none
   * @param securePort the locator's secure port, or 0 for none
   * @param requestPort the port the request came in on
   */
  public static String standardLink
    (int standardPort
    ,int securePort
    ,String basePath
    ,boolean secureOnly
    ,boolean requestSecure
    ,int requestPort
    ,String path
    )
  {
    return new PublicLocator
      ("app.example.com"
      ,port(standardPort)
      ,port(securePort)
      ,basePath
      ,secureOnly
      )
      .standardLink(path,request(requestSecure,requestPort));
  }

  /**
   * <p>secureLink for a plain request on port 80.
   * </p>
   */
  public static String secureLink(boolean secureOnly,String path)
  {
    return new PublicLocator("app.example.com",null,null,"",secureOnly)
      .secureLink(path,request(false,80));
  }

  private static Integer port(int port)
  { return port!=0?Integer.valueOf(port):null;
  }

  private static HttpServletRequest request(boolean secure,int port)
  {
    return (HttpServletRequest) Proxy.newProxyInstance
      (LocatorFixture.class.getClassLoader()
      ,new Class<?>[] {HttpServletRequest.class}
      ,(proxy,method,args) ->
        {
          switch (method.getName())
          {
            case "isSecure": return Boolean.valueOf(secure);
            case "getServerPort": return Integer.valueOf(port);
            case "getServerName": return "req.example.com";
            default: return null;
          }
        }
      );
  }
}
