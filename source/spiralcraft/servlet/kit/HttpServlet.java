//
// Copyright (c) 1998,2005 Michael Toth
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
package spiralcraft.servlet.kit;

import java.io.IOException;
import java.io.PrintWriter;

import java.util.Enumeration;
import java.util.Set;

import javax.servlet.Servlet;
import javax.servlet.ServletConfig;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.ServletException;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import spiralcraft.lang.util.Configurator;
import spiralcraft.log.ClassLog;
import spiralcraft.log.Level;
import spiralcraft.vfs.Resource;
import spiralcraft.vfs.UnresolvableURIException;



/**
 * <p>Base class for web servlets, with useful utility methods to simplify
 *  implementations.
 * </p>
 */
public class HttpServlet
  implements Servlet
{

  protected final ClassLog log=
      ClassLog.getInstance(getClass());
  protected Level debugLevel=
      ClassLog.getInitialDebugLevel(getClass(), null);
  
  public static final String METHOD_GET="GET";
  public static final String METHOD_HEAD="HEAD";
  public static final String METHOD_POST="POST";
  public static final String METHOD_PUT="PUT";
  public static final String METHOD_OPTIONS="OPTIONS";
  public static final String METHOD_TRACE="TRACE";
  public static final String METHOD_DELETE="DELETE";

  private static final String[][] METHODS
    ={{METHOD_GET,"doGet"}
     ,{METHOD_HEAD,"doHead"}
     ,{METHOD_POST,"doPost"}
     ,{METHOD_PUT,"doPut"}
     ,{METHOD_DELETE,"doDelete"}
     ,{METHOD_OPTIONS,"doOptions"}
     ,{METHOD_TRACE,"doTrace"}
     };

  private ServletConfig config;
  protected Set<String> recognizedParameters;
  protected boolean autoConfigure;
  protected Configurator<?> configurator;
  protected ContextAdapter contextAdapter;
  

  @Override
  @SuppressWarnings("unchecked")
  public void init(ServletConfig config)
    throws ServletException
  { 
    this.config=config;
    this.contextAdapter=new ContextAdapter(config.getServletContext());
    
    Enumeration<String> names=config.getInitParameterNames();
    while (names.hasMoreElements())
    {
      String name=names.nextElement();
      if (recognizedParameters!=null 
          && !recognizedParameters.contains(name)
         )
      {
        throw new ServletException
          ("Unrecognized init parameter '"+name+"'. Recognized parameters are "
          +" "+recognizedParameters.toString()
          );
      }
      setInitParameter(name,config.getInitParameter(name));
      
    }    
  }
  
  /**
   * <p>Override to handle initialization parameters. The default
   *   implementation invokes the automatic configuration mechanism
   *   if autoConfigure=true (the default case) which maps the name and
   *   value to the bean properties if this object.
   * </p>
   * 
   * <p>Used in conjunction with the protected 'recognizedParameters' set,
   *   parameters not listed in the set will not reach this method.
   * </p>
   * 
   * 
   * @param name
   * @param value
   * @throws ServletException
   */
  protected void setInitParameter(String name,String value)
    throws ServletException
  { 
    if (autoConfigure)
    {
      if (configurator==null)
      { configurator=Configurator.forBean(this);
      }
      configurator.set(name,value);
    }
  }
  
  @Override
  public void destroy()
  {
  }
  
  /**
   * 
   * @param request
   * @param response
   * @throws ServletException
   * @throws IOException
   */
  protected void doGet(HttpServletRequest request,HttpServletResponse response)
    throws ServletException,IOException
  {
  }
  
  /**
   * 
   * @param request
   * @param response
   * @throws ServletException
   * @throws IOException
   */
  protected void doHead(HttpServletRequest request,HttpServletResponse response)
    throws ServletException,IOException
  { 
  }

  /**
   * 
   * @param request
   * @param response
   * @throws ServletException
   * @throws IOException
   */
  protected void doPost(HttpServletRequest request,HttpServletResponse response)
    throws ServletException,IOException
  {
  }

  /**
   *   
   * @param request
   * @param response
   * @throws ServletException
   * @throws IOException
   */ 
  protected void doPut(HttpServletRequest request,HttpServletResponse response)
    throws ServletException,IOException
  { sendMethodNotAllowed(response);
  }

  /**
   * 
   * @param request
   * @param response
   * @throws ServletException
   * @throws IOException
   */
  protected void doOptions(HttpServletRequest request,HttpServletResponse response)
    throws ServletException,IOException
  { 
  }

  /**
   * 
   * @param request
   * @param response
   * @throws ServletException
   * @throws IOException
   */
  protected void doTrace(HttpServletRequest request,HttpServletResponse response)
    throws ServletException,IOException
  {
  }

  /**
   * 
   * @param request
   * @param response
   * @throws ServletException
   * @throws IOException
   */
  protected void doDelete(HttpServletRequest request,HttpServletResponse response)
    throws ServletException,IOException
  { sendMethodNotAllowed(response);
  }

  /**
   * <p>Answer a method that the servlet does not have with a 405, which lists
   *   those it has: the "do" methods of its class and the classes it extends,
   *   up to this one.
   * </p>
   */
  protected void sendMethodNotAllowed(HttpServletResponse response)
    throws IOException
  {
    if (response.isCommitted())
    { return;
    }
    StringBuilder allow=new StringBuilder();
    for (String[] method:METHODS)
    {
      if (hasMethod(method[1]))
      { allow.append(allow.length()>0?", ":"").append(method[0]);
      }
    }
    response.setHeader("Allow",allow.toString());
    response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
  }

  private boolean hasMethod(String name)
  {
    for (Class<?> type=getClass()
        ;type!=HttpServlet.class
        ;type=type.getSuperclass()
        )
    {
      try
      {
        type.getDeclaredMethod
          (name,HttpServletRequest.class,HttpServletResponse.class);
        return true;
      }
      catch (NoSuchMethodException x)
      { // In a class it extends, or not at all
      }
    }
    return false;
  }

  protected void service
    (HttpServletRequest httpRequest
    ,HttpServletResponse httpResponse
    )
    throws ServletException,IOException
  {
    String method=httpRequest.getMethod().intern();

    if (method==METHOD_GET)
    { doGet(httpRequest,httpResponse);
    }
    else if (method==METHOD_HEAD)
    { doHead(httpRequest,httpResponse);
    }
    else if (method==METHOD_POST)
    { doPost(httpRequest,httpResponse);
    }
    else if (method==METHOD_PUT)
    { doPut(httpRequest,httpResponse);
    }
    else if (method==METHOD_OPTIONS)
    { doOptions(httpRequest,httpResponse);
    }
    else if (method==METHOD_TRACE)
    { doTrace(httpRequest,httpResponse);
    }
    else if (method==METHOD_DELETE)
    { doDelete(httpRequest,httpResponse);
    }
    else
    { sendMethodNotAllowed(httpResponse);
    }
  
  }
  
  /**
   * <p>Provides a default implementation of service(request,response) which
   *   delegates handling to different methods according to the HTTP request
   *   method.
   * </p>
   */
  @Override
  public void service(ServletRequest request,ServletResponse response)
    throws ServletException,IOException
  {
    service((HttpServletRequest) request,(HttpServletResponse) response);
    
  }

  @Override
  public ServletConfig getServletConfig()
  { return config;
  }
  
  @Override
  public String getServletInfo()
  { return getClass().getName();
  }
  
  protected void throwServletException(String message,Throwable cause)
    throws ServletException
  {
    ServletException x=new ServletException(message);
    if (cause!=null)
    { x.initCause(cause);
    }
    throw x;
  }
  
  /**
   * Return the path within the servlet context of the request. Effectively
   *   concatenates the servletPath+pathInfo
   */
  protected String getContextRelativePath(HttpServletRequest request)
  { return contextAdapter.getRelativePath(request);
  }

  /**
   * Redirect a request to the same URL with a trailing slash, which is the
   *  canonical form for referencing a container.
   * 
   * @param request
   * @param response
   */
  protected void redirectToContainer
    (HttpServletRequest request,HttpServletResponse response)
    throws IOException
  {
    StringBuilder buf=new StringBuilder();
    buf.append(RequestPath.link(request.getRequestURI()));
    buf.append("/");
    if (request.getQueryString()!=null)
    { 
      buf.append("?");
      buf.append(request.getQueryString());
    }
    response.sendRedirect(response.encodeRedirectURL(buf.toString()));    
  }
  
  /**
   * <p>Return a spiralcraft.vfs.Resource that provides access to a
   *   resource relative to the ServletContext, whether it exists or not.
   * </p>
   */
  public Resource getResource(String contextRelativePath)
    throws ServletException,UnresolvableURIException
  { return contextAdapter.getResource(contextRelativePath);
  }
  
  public void sendError(ServletResponse servletResponse,Throwable x)
    throws IOException
  {
    HttpServletResponse response=(HttpServletResponse) servletResponse;
    response.setStatus(501);
    
    PrintWriter printWriter=new PrintWriter(response.getWriter());
    printWriter.write(x.toString());

    x.printStackTrace(printWriter);
    printWriter.flush();
  }
  
  public void setDebug()
  { this.debugLevel=Level.DEBUG;
  }
  
  public void setDebugLevel(Level debugLevel)
  { this.debugLevel=debugLevel;
  }
}
