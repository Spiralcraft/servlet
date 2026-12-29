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
package spiralcraft.servlet.kit;

import java.io.ByteArrayOutputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;

import javax.servlet.http.HttpServletRequest;

/**
 * <p>The forms of the path of a request.
 * </p>
 *
 * <ul>
 *   <li>As sent: "/a/../my%20files//x", what getRequestURI() gives.</li>
 *   <li>Decoded: "/my files//x", what getServletPath() and getPathInfo()
 *     are parts of. It has no "." or ".." segments, not even one which an
 *     encoded "/" hid.</li>
 *   <li>To match: "/my files/x", the decoded path without empty segments.
 *     Filters and constraints judge this one, and files are looked up by
 *     it, so that what is judged is what is served.</li>
 * </ul>
 *
 * <p>And its whole address, with the query, which the servlet API gives in
 *   parts only.
 * </p>
 */
public class RequestPath
{
  private static final String UNENCODED="-._~!$&'()*+,;=:@/";
  private static final String HEX="0123456789ABCDEF";

  /**
   * <p>The decoded form of a path as sent. What is not UTF-8 becomes the
   *   replacement character.
   * </p>
   *
   * @return null if there is a "%" without two hexadecimal digits after it
   */
  public static String decode(String raw)
  {
    boolean encoded=raw.indexOf('%')>=0;
    if (!encoded && raw.indexOf("/.")<0 && !raw.startsWith("."))
    { return raw;
    }
    String path=removeDots(raw);
    if (!encoded)
    { return path;
    }
    path=decodeEscapes(path);
    return path==null?null:removeDots(path);
  }

  /**
   * <p>The form to match of a decoded path, which can be null.
   * </p>
   */
  public static String match(String path)
  {
    if (path==null || path.indexOf("//")<0)
    { return path;
    }
    StringBuilder ret=new StringBuilder(path.length());
    for (int i=0;i<path.length();i++)
    {
      char c=path.charAt(i);
      if (c!='/' || ret.length()==0 || ret.charAt(ret.length()-1)!='/')
      { ret.append(c);
      }
    }
    return ret.toString();
  }

  /**
   * <p>Encode a decoded path for a URI or a header.
   * </p>
   */
  public static String encode(String path)
  {
    StringBuilder ret=new StringBuilder(path.length()+16);
    for (byte b: path.getBytes(StandardCharsets.UTF_8))
    {
      char c=(char) (b & 0xFF);
      if ((c>='a' && c<='z') || (c>='A' && c<='Z') || (c>='0' && c<='9')
          || UNENCODED.indexOf(c)>=0
         )
      { ret.append(c);
      }
      else
      { ret.append('%').append(HEX.charAt(c>>4)).append(HEX.charAt(c & 15));
      }
    }
    return ret.toString();
  }

  /**
   * <p>The URI of a request, as sent, for a redirect or a link to it. Of
   *   several "/" at the start only one is left, since a browser takes
   *   "//name" for another host, and "\" for "/".
   * </p>
   */
  public static String link(String requestURI)
  {
    int end=0;
    while (end<requestURI.length() && "/\\".indexOf(requestURI.charAt(end))>=0)
    { end++;
    }
    return end>1 && requestURI.startsWith("/")
      ?"/"+requestURI.substring(end)
      :requestURI;
  }

  /**
   * <p>The whole address of a request, with its query as sent, for a link
   *   back to it. getRequestURL() has no query.
   * </p>
   */
  public static String fullRequestURL(HttpServletRequest request)
  {
    String query=request.getQueryString();
    return request.getRequestURL()+(query!=null?"?"+query:"");
  }

  /**
   * <p>The whole address of a request, with its query, as a URI. What
   *   browsers send and a URI does not take, such as "|", is escaped in the
   *   path and the query; a host name with it fails.
   * </p>
   */
  public static URI fullRequestURI(HttpServletRequest request)
  {
    String url=fullRequestURL(request);
    int path=url.indexOf('/',url.indexOf("://")+3);
    StringBuilder ret=new StringBuilder(url.length());
    ret.append(url,0,path);
    for (char c: url.substring(path).toCharArray())
    {
      if (c<=' ' || c==127 || "\"<>\\^`{|}".indexOf(c)>=0)
      { ret.append(String.format("%%%02X",(int) c));
      }
      else
      { ret.append(c);
      }
    }
    return URI.create(ret.toString());
  }

  /**
   * <p>Encode a decoded path below some folder as a URI reference that stays
   *   below it: a name such as "file:" is not read as a scheme, nor a "/" at
   *   the start as the root.
   * </p>
   */
  public static String reference(String relativePath)
  { return "./"+encode(relativePath);
  }

  /**
   * Resolves the "." and ".." segments, also those with an encoded ".". A
   *   ".." with nothing before it is dropped (RFC 3986, 5.2.4).
   */
  private static String removeDots(String path)
  {
    boolean rooted=path.startsWith("/");
    if (rooted && path.indexOf("/.")<0 && path.indexOf("/%2")<0)
    { return path;
    }
    StringBuilder ret=new StringBuilder(path.length());
    String[] segments=(rooted?path.substring(1):path).split("/",-1);
    for (int i=0;i<segments.length;i++)
    {
      String segment
        =segments[i].indexOf('%')<0
        ?segments[i]
        :segments[i].replace("%2e",".").replace("%2E",".");
      boolean up=segment.equals("..");
      if (up)
      { ret.setLength(Math.max(ret.lastIndexOf("/"),0));
      }
      if (!up && !segment.equals("."))
      { ret.append('/').append(segments[i]);
      }
      else if (i==segments.length-1)
      { ret.append('/');
      }
    }
    return rooted?ret.toString():ret.substring(1);
  }

  private static String decodeEscapes(String path)
  {
    StringBuilder ret=new StringBuilder(path.length());
    ByteArrayOutputStream bytes=new ByteArrayOutputStream();
    int i=0;
    while (i<path.length())
    {
      if (path.charAt(i)!='%')
      { ret.append(path.charAt(i++));
      }
      else
      {
        bytes.reset();
        while (i<path.length() && path.charAt(i)=='%')
        {
          int high=i+2<path.length()?hexDigit(path.charAt(i+1)):-1;
          int low=high<0?-1:hexDigit(path.charAt(i+2));
          if (low<0)
          { return null;
          }
          bytes.write(high*16+low);
          i+=3;
        }
        ret.append(new String(bytes.toByteArray(),StandardCharsets.UTF_8));
      }
    }
    return ret.toString();
  }

  private static int hexDigit(char c)
  { return c<128?Character.digit(c,16):-1;
  }
}
