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
package spiralcraft.servlet.kit.test;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import spiralcraft.servlet.kit.SecurityHeaderModifier;

/**
 * <p>Runs a SecurityHeaderModifier against a stub request and response,
 *   for the assertions of SecurityHeaderModifierTest.assy.xml.
 * </p>
 */
public class HeaderFixture
{

  /**
   * <p>The Strict-Transport-Security value the modifier leaves on the
   *   response, or "" for none.
   * </p>
   *
   * @param maxAge hstsMaxAge, or -1 to leave it unset
   * @param existing a value the response already has, or "" for none
   */
  public static String hsts
    (int maxAge
    ,boolean includeSubDomains
    ,boolean secure
    ,String existing
    )
  {
    SecurityHeaderModifier modifier=new SecurityHeaderModifier();
    if (maxAge>=0)
    { modifier.setHstsMaxAge(maxAge);
    }
    modifier.setHstsIncludeSubDomains(includeSubDomains);
    Map<String,String> headers=new HashMap<>();
    if (!existing.isEmpty())
    {
      headers.put
        (SecurityHeaderModifier.HDR_STRICT_TRANSPORT_SECURITY,existing);
    }
    modifier.modify(request(secure),response(headers));
    return value
      (headers,SecurityHeaderModifier.HDR_STRICT_TRANSPORT_SECURITY);
  }

  /**
   * <p>The X-Content-Type-Options value with HSTS configured, or "".
   * </p>
   */
  public static String nosniff(boolean secure)
  {
    SecurityHeaderModifier modifier=new SecurityHeaderModifier();
    modifier.setHstsMaxAge(300);
    Map<String,String> headers=new HashMap<>();
    modifier.modify(request(secure),response(headers));
    return value(headers,SecurityHeaderModifier.HDR_CONTENT_TYPE_OPTIONS);
  }

  private static String value(Map<String,String> headers,String name)
  {
    String value=headers.get(name);
    return value!=null?value:"";
  }

  private static HttpServletRequest request(boolean secure)
  {
    return (HttpServletRequest) Proxy.newProxyInstance
      (HeaderFixture.class.getClassLoader()
      ,new Class<?>[] {HttpServletRequest.class}
      ,(proxy,method,args) ->
        "isSecure".equals(method.getName())?Boolean.valueOf(secure):null
      );
  }

  private static HttpServletResponse response(Map<String,String> headers)
  {
    return (HttpServletResponse) Proxy.newProxyInstance
      (HeaderFixture.class.getClassLoader()
      ,new Class<?>[] {HttpServletResponse.class}
      ,(proxy,method,args) ->
        {
          switch (method.getName())
          {
            case "containsHeader":
              return Boolean.valueOf(headers.containsKey(args[0]));
            case "setHeader":
              headers.put((String) args[0],(String) args[1]);
              return null;
            default:
              return null;
          }
        }
      );
  }
}
