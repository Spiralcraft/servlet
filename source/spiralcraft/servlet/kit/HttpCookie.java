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

import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

import javax.servlet.http.Cookie;

/**
 * <p>A Cookie in the form of the later servlet API, for the servlet 2.4 API:
 *   HttpOnly as in Servlet 3.0, and the generic attributes of Servlet 6.0
 *   (setAttribute, getAttribute, getAttributes).
 * </p>
 *
 * <p>Moving to a later servlet API replaces this class with the standard
 *   Cookie; code that creates an HttpCookie then creates a Cookie.
 * </p>
 *
 * <p>Domain, Max-Age, Path and Secure are kept by the base class, so the
 *   named setters and the generic attribute forms agree. Every other
 *   attribute is kept in a map with case-insensitive names.
 * </p>
 */
public class HttpCookie
  extends Cookie
{

  public static final String DOMAIN="Domain";
  public static final String MAX_AGE="Max-Age";
  public static final String PATH="Path";
  public static final String SECURE="Secure";
  public static final String HTTP_ONLY="HttpOnly";

  private static final String EMPTY="";
  private static final String TSPECIALS="()<>@,;:\\\"/[]?={} \t";

  private TreeMap<String,String> attributes;

  public HttpCookie(String name,String value)
  { super(name,value);
  }

  /**
   * Mark this cookie as HttpOnly, hiding it from client script.
   */
  public void setHttpOnly(boolean httpOnly)
  { putAttribute(HTTP_ONLY,httpOnly?EMPTY:null);
  }

  public boolean isHttpOnly()
  { return EMPTY.equals(getAttribute(HTTP_ONLY));
  }

  /**
   * <p>Set an attribute of the cookie, or remove it with a null value. An
   *   attribute with no value, such as HttpOnly, has the empty string.
   * </p>
   *
   * <p>Domain, Max-Age, Path and Secure go to the base class setters. Secure
   *   is set by any non-null value. A Domain, once set, cannot be removed,
   *   since the servlet 2.4 Cookie has no way to clear it.
   * </p>
   *
   * @throws IllegalArgumentException if the name is not an HTTP token, or the
   *   value contains ';', CR or LF
   */
  public void setAttribute(String name,String value)
  {
    if (!isToken(name))
    {
      throw new IllegalArgumentException
        ("Cookie attribute name is not a token: '"+name+"'");
    }
    if (value!=null && !isSafeValue(value))
    {
      throw new IllegalArgumentException
        ("Cookie attribute value contains ';', CR or LF: "+name);
    }

    if (name.equalsIgnoreCase(DOMAIN))
    {
      if (value!=null)
      { setDomain(value);
      }
      else if (getDomain()!=null)
      {
        throw new IllegalArgumentException
          ("Cookie Domain cannot be removed once set");
      }
    }
    else if (name.equalsIgnoreCase(MAX_AGE))
    { setMaxAge(value!=null?Integer.parseInt(value):-1);
    }
    else if (name.equalsIgnoreCase(PATH))
    { setPath(value);
    }
    else if (name.equalsIgnoreCase(SECURE))
    { setSecure(value!=null);
    }
    else
    { putAttribute(name,value);
    }
  }

  /**
   * The value of the named attribute, or null if it is not set. Max-Age is
   *   null when the base value is negative (no Max-Age); Secure and HttpOnly
   *   are the empty string when set.
   */
  public String getAttribute(String name)
  {
    if (name==null)
    { return null;
    }
    else if (name.equalsIgnoreCase(DOMAIN))
    { return getDomain();
    }
    else if (name.equalsIgnoreCase(MAX_AGE))
    { return getMaxAge()>=0?Integer.toString(getMaxAge()):null;
    }
    else if (name.equalsIgnoreCase(PATH))
    { return getPath();
    }
    else if (name.equalsIgnoreCase(SECURE))
    { return getSecure()?EMPTY:null;
    }
    else
    { return attributes!=null?attributes.get(name):null;
    }
  }

  /**
   * A read-only view of every attribute that is set, named as set.
   */
  public Map<String,String> getAttributes()
  {
    TreeMap<String,String> all
      =new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
    putIfSet(all,DOMAIN);
    putIfSet(all,MAX_AGE);
    putIfSet(all,PATH);
    putIfSet(all,SECURE);
    if (attributes!=null)
    { all.putAll(attributes);
    }
    return Collections.unmodifiableMap(all);
  }

  @Override
  public Object clone()
  {
    HttpCookie clone=(HttpCookie) super.clone();
    if (attributes!=null)
    { clone.attributes=new TreeMap<>(attributes);
    }
    return clone;
  }

  private void putIfSet(Map<String,String> map,String name)
  {
    String value=getAttribute(name);
    if (value!=null)
    { map.put(name,value);
    }
  }

  private void putAttribute(String name,String value)
  {
    if (value==null)
    {
      if (attributes!=null)
      { attributes.remove(name);
      }
    }
    else
    {
      if (attributes==null)
      { attributes=new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
      }
      attributes.put(name,value);
    }
  }

  private static boolean isToken(String name)
  {
    if (name==null || name.isEmpty())
    { return false;
    }
    for (int i=0;i<name.length();i++)
    {
      char c=name.charAt(i);
      if (c<0x21 || c>0x7E || TSPECIALS.indexOf(c)>=0)
      { return false;
      }
    }
    return true;
  }

  private static boolean isSafeValue(String value)
  {
    return value.indexOf(';')<0
      && value.indexOf('\r')<0
      && value.indexOf('\n')<0;
  }
}