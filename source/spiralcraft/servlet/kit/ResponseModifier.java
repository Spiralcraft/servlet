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
import javax.servlet.http.HttpServletResponse;

/**
 * <p>Modifies a response once, just before its headers are sent: it may
 *   set, change or remove headers. It is not a filter: it does not wrap the
 *   request or the response and does not see the body.
 * </p>
 *
 * <p>An instance serves every response of the context it is installed in,
 *   concurrently.
 * </p>
 */
public interface ResponseModifier
{
  /**
   * Called once per response, before its headers are sent.
   */
  void modify(HttpServletRequest request,HttpServletResponse response);
}
