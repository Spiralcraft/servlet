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
package spiralcraft.servlet.webui;

/**
 * <p>Ends the request of a page with a 403, before any more of the page is
 *   run. Thrown by a component which is given something it must not act on.
 * </p>
 */
public class ForbiddenException
  extends RuntimeException
{
  private static final long serialVersionUID=1L;

  /**
   * @param message What the client is told
   */
  public ForbiddenException(String message)
  { super(message);
  }
}
