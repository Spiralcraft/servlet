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

/**
 * <p>Why a request reached the resource that serves it: the original
 *   request, or a forward, include or error dispatch. Mirrors
 *   DispatcherType of the later servlet API (Servlet 3.0), for the servlet
 *   2.4 API; moving to a later API replaces it with that type.
 * </p>
 *
 * <p>ASYNC is added when an engine dispatches asynchronously.
 * </p>
 */
public enum DispatcherType
{
  FORWARD
  ,INCLUDE
  ,REQUEST
  ,ERROR
}