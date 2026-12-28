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

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Proxy;
import java.net.URI;
import java.util.Properties;

import javax.servlet.Servlet;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import spiralcraft.app.Dispatcher;
import spiralcraft.app.Message;
import spiralcraft.app.MessageHandlerChain;
import spiralcraft.app.State;
import spiralcraft.data.persist.AbstractXmlObject;
import spiralcraft.lang.BindException;
import spiralcraft.servlet.autofilter.ErrorFilter;
import spiralcraft.servlet.kit.ContextAdapter;
import spiralcraft.servlet.kit.StandardFilterConfig;
import spiralcraft.servlet.kit.StandardServletConfig;
import spiralcraft.servlet.vfs.FileServlet;
import spiralcraft.servlet.webui.ControlState;
import spiralcraft.servlet.webui.ServiceContext;
import spiralcraft.servlet.webui.components.html.ErrorTag;
import spiralcraft.servlet.webui.components.html.TextInput;
import spiralcraft.textgen.OutputContext;
import spiralcraft.util.Path;
import spiralcraft.util.PathPattern;

/**
 * <p>What a client gets to see of the server's own files and exceptions,
 *   for the assertions of ExposureTest.assy.xml. A setting is the value of
 *   spiralcraft.servlet.showExceptions, or "" for not set.
 * </p>
 */
public class ExposureFixture
{
  private static final String SECRET="secret-in-exception";

  /**
   * <p>The status a FileServlet answers for a path it hides, or 0 when it
   *   does not hide it.
   * </p>
   */
  public static int hiddenStatus(String path)
    throws IOException,ServletException
  {
    FileServlet servlet=new FileServlet();
    boolean hidden=false;
    for (PathPattern pattern: servlet.getHiddenPaths())
    { hidden=hidden || pattern.matches(new Path(path,'/'));
    }
    if (!hidden)
    { return 0;
    }
    servlet.init
      (new StandardServletConfig("file",context(""),new Properties()));
    int[] status=new int[1];
    servlet.service(request(path),response(status,new StringWriter()));
    return status[0];
  }

  /**
   * <p>Whether a FileServlet lists directories, with permitDirListing as an
   *   init parameter, or with none when it is "".
   * </p>
   */
  public static boolean listsWithParameter(String value)
    throws ServletException
  {
    Properties params=new Properties();
    if (!value.isEmpty())
    { params.setProperty("permitDirListing",value);
    }
    FileServlet servlet=new FileServlet();
    servlet.init(new StandardServletConfig("file",context(""),params));
    return servlet.getPermitDirListing();
  }

  /**
   * <p>Whether a FileServlet lists directories when its assembly says not to,
   *   as the configuration of a web application does.
   * </p>
   */
  public static boolean listsWithProperty()
    throws BindException
  {
    return ((FileServlet) AbstractXmlObject.<Servlet>instantiate
      (URI.create("class:/spiralcraft/servlet/test/UnlistedFileServlet"))
        .get()).getPermitDirListing();
  }

  /**
   * <p>The status and body for a container whose filters did not load.
   * </p>
   */
  public static String filterError(String setting)
    throws IOException,ServletException
  {
    int[] status=new int[1];
    StringWriter body=new StringWriter();
    boolean[] passed=new boolean[1];
    ErrorFilter filter=new ErrorFilter();
    filter.setThrowable(new IllegalStateException(SECRET));
    filter.init(new StandardFilterConfig(null,context(setting),null));
    filter.doFilter
      (request("/")
      ,response(status,body)
      ,(request,response) -> passed[0]=true
      );
    return status[0]
      +(body.toString().contains(SECRET)?" shown":" not shown")
      +(passed[0]?" passed":" blocked");
  }

  /**
   * <p>What an ErrorTag renders for a control with an exception.
   * </p>
   */
  public static String formError(String setting)
    throws IOException
  {
    String html=renderError(setting,"message for the user");
    return (html.contains("message for the user")?"message":"no message")
      +(html.contains("<!--")?" trace":" no trace");
  }

  /**
   * <p>The error text an ErrorTag shows the user for a message.
   * </p>
   */
  public static String errorText(String message)
    throws IOException
  {
    String html=renderError("",message);
    String start="error-detail\">";
    int pos=html.indexOf(start)+start.length();
    return html.substring(pos,html.indexOf("</span>",pos));
  }

  /**
   * <p>Whether a message with markup, or with the end of a comment, leaves
   *   any of it live in the page, the developer's trace included.
   * </p>
   */
  public static boolean traceIsInert()
    throws IOException
  {
    String html=renderError("true","--><b>typed</b>");
    return html.contains("<!--")
      && !html.contains("<b>")
      && html.indexOf("-->")==html.lastIndexOf("-->");
  }

  /**
   * <p>Whether a message of two lines shows as two lines, and keeps its line
   *   break as it is in the developer's trace.
   * </p>
   */
  public static boolean linesAreKept()
    throws IOException
  {
    String html=renderError("true","one\ntwo");
    int trace=html.indexOf("<!--");
    return html.substring(0,trace).contains("one<BR>two")
      && html.substring(trace).contains("one\ntwo");
  }

  private static String renderError(String setting,String message)
    throws IOException
  {
    ControlState<Object> state=new ControlState<Object>(new TextInput<Object>());
    state.setException
      (new IllegalStateException
        (message,new IllegalStateException(SECRET+"-cause"))
      );
    StringWriter out=new StringWriter();
    ServiceContext service=new ServiceContext(out,false,null)
    {
      @Override
      public ContextAdapter getServletContext()
      { return new ContextAdapter(context(setting));
      }

      @Override
      public State getState()
      { return state;
      }
    };
    OutputContext.push(out);
    try
    { new OpenErrorTag().render(service);
    }
    finally
    { OutputContext.pop();
    }
    return out.toString();
  }

  private static class OpenErrorTag
    extends ErrorTag
  {
    void render(Dispatcher context)
      throws IOException
    { renderContent(context,(Message) null,(MessageHandlerChain) null);
    }
  }

  private static ServletContext context(String setting)
  {
    return (ServletContext) Proxy.newProxyInstance
      (ExposureFixture.class.getClassLoader()
      ,new Class<?>[] {ServletContext.class}
      ,(proxy,method,args) ->
        "getInitParameter".equals(method.getName())
        && "spiralcraft.servlet.showExceptions".equals(args[0])
        && !setting.isEmpty()
        ?setting:null
      );
  }

  private static HttpServletRequest request(String path)
  {
    return (HttpServletRequest) Proxy.newProxyInstance
      (ExposureFixture.class.getClassLoader()
      ,new Class<?>[] {HttpServletRequest.class}
      ,(proxy,method,args) ->
        "getServletPath".equals(method.getName())
        || "getRequestURI".equals(method.getName())
        ?path:null
      );
  }

  private static HttpServletResponse response(int[] status,StringWriter body)
  {
    PrintWriter writer=new PrintWriter(body);
    return (HttpServletResponse) Proxy.newProxyInstance
      (ExposureFixture.class.getClassLoader()
      ,new Class<?>[] {HttpServletResponse.class}
      ,(proxy,method,args) ->
        {
          switch (method.getName())
          {
            case "sendError":
            case "setStatus":
              status[0]=(Integer) args[0];
              return null;
            case "getWriter":
              return writer;
            default:
              return null;
          }
        }
      );
  }
}
