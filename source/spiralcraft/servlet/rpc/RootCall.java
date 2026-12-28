package spiralcraft.servlet.rpc;

import java.io.IOException;

import javax.servlet.http.HttpServletRequest;

import spiralcraft.util.Path;


public class RootCall
  implements Call
{
  final Response response;
  final Request request;
  final Path nextPath;
  final String pathInfo;
  
  public RootCall(HttpServletRequest request,String pathInfo)
  { 
    this.request=new Request(request);
    this.response=new Response();
    this.pathInfo=pathInfo;
    // A dispatched request can have its query in its URI and path info. A
    //   decoded "?" is a part of a name.
    String uri=request.getRequestURI();
    int query=uri==null?-1:uri.indexOf('?');
    if (query<0 || !pathInfo.endsWith(uri.substring(query)))
    { nextPath=new Path(pathInfo);
    }
    else
    {
      nextPath
        =new Path
          (pathInfo.substring(0,pathInfo.length()-(uri.length()-query)));
    }
  }
  
  @Override
  public Path getNextPath()
  { return nextPath;
  }
  
  @Override
  public String getPathInfo()
  { return pathInfo;
  }
  
  public Request getRequest()
  { return request;
  }
  
  public Response getResponse()
  { return response;
  }
  
  void init(HttpServletRequest request)
    throws IOException
  {

  }
  
  /**
   * <p>Release what the request holds, once the reply is written
   * </p>
   */
  void release()
  { request.release();
  }

  public void respond(int statusCode,String message)
  { 
    response.setText(message);
    response.setStatus(statusCode);
  }
  
  public void respond(Response r)
  { 
    response.status=r.status;
    response.contentType=r.contentType;
    response.result=r.result;
  }
  
}
