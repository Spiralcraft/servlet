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

import javax.servlet.ServletContext;

import spiralcraft.servlet.kit.InternalHttpServletRequest;

/**
 * <p>What a request of the kit asks its context for, when it is asked for a
 *   dispatcher, and what it gives as its URL, for the assertions of
 *   DispatchPathTest.assy.xml.
 * </p>
 */
public class DispatchFixture
{
  /**
   * @param contextPath the path of the context, or ""
   * @param servletPath the path the servlet is mapped to, without its "/*"
   * @param pathInfo the rest of the path of the request, or ""
   * @param path the path a dispatcher is asked for
   * @return the path the context is asked for
   */
  public static String asked
    (String contextPath,String servletPath,String pathInfo,String path)
  {
    String[] seen=new String[1];
    InternalHttpServletRequest request=new InternalHttpServletRequest();
    request.start();
    request.setServletContext(context(seen));
    request.setRequestURI(contextPath+servletPath+pathInfo);
    request.updateContextPath(contextPath);
    request.updateServletPath(servletPath);
    request.getRequestDispatcher(path);
    return seen[0];
  }

  /**
   * @return the end of the URL of a request, from its path on
   */
  public static String url(String requestURI,String queryString)
  {
    InternalHttpServletRequest request
      =new InternalHttpServletRequest()
    {
      @Override
      public String getQueryString()
      { return queryString;
      }
    };
    request.start();
    request.setRequestURI(requestURI);
    String url=request.getRequestURL().toString();
    return url.substring(url.indexOf(requestURI));
  }

  private static ServletContext context(String[] seen)
  {
    return (ServletContext) Proxy.newProxyInstance
      (DispatchFixture.class.getClassLoader()
      ,new Class<?>[] {ServletContext.class}
      ,(proxy,method,args) ->
      {
        if (method.getName().equals("getRequestDispatcher"))
        { seen[0]=(String) args[0];
        }
        return null;
      }
      );
  }
}
