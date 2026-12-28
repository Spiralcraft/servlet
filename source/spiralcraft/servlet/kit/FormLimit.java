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

import javax.servlet.http.HttpServletRequest;

/**
 * <p>The size of the values of a form that a site accepts, which a server
 *   gives to the readers of a multipart request in a request attribute, since
 *   only they can tell the values from the files.
 * </p>
 */
public class FormLimit
{
  public static final String ATTRIBUTE_NAME="spiralcraft.servlet.maxFormSize";

  /**
   * <p>The limit of a request in bytes, or 0 if it has none
   * </p>
   */
  public static long of(HttpServletRequest request)
  {
    Object limit=request.getAttribute(ATTRIBUTE_NAME);
    return limit instanceof Long?(Long) limit:0;
  }
}
