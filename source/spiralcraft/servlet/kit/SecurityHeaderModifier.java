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

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import spiralcraft.log.ClassLog;

/**
 * <p>Adds the baseline security headers to a response, as a
 *   ResponseModifier installed on a server's service context. The place
 *   for further security items.
 * </p>
 *
 * <p>nosniff (default true) sends X-Content-Type-Options: nosniff, unless
 *   the response already has the header.
 * </p>
 *
 * <p>logNosniffMismatches (default false) logs a warning for each 2xx
 *   response to a script, worker or style request whose content type the
 *   browser would refuse under nosniff, whether or not the header is sent,
 *   so a server can run log-only before it sends the header.
 * </p>
 *
 * <p>The switches are set when the server is configured and are not
 *   changed while it runs.
 * </p>
 */
public class SecurityHeaderModifier
  implements ResponseModifier
{
  private static final ClassLog log
    =ClassLog.getInstance(SecurityHeaderModifier.class);

  public static final String HDR_CONTENT_TYPE_OPTIONS
    ="X-Content-Type-Options";
  public static final String HDR_SEC_FETCH_DEST="Sec-Fetch-Dest";
  public static final String HDR_STRICT_TRANSPORT_SECURITY
    ="Strict-Transport-Security";

  /** The destinations that take a JavaScript MIME type */
  private static final Set<String> SCRIPT_DESTINATIONS
    =new HashSet<String>
      (Arrays.asList("script","worker","sharedworker","serviceworker"));

  private static final String STYLE_DESTINATION="style";
  private static final String CSS_TYPE="text/css";

  /** The JavaScript MIME type essences of the WHATWG MIME Sniffing standard */
  private static final Set<String> JAVASCRIPT_TYPES
    =new HashSet<String>
      (Arrays.asList
        ("application/ecmascript"
        ,"application/javascript"
        ,"application/x-ecmascript"
        ,"application/x-javascript"
        ,"text/ecmascript"
        ,"text/javascript"
        ,"text/javascript1.0"
        ,"text/javascript1.1"
        ,"text/javascript1.2"
        ,"text/javascript1.3"
        ,"text/javascript1.4"
        ,"text/javascript1.5"
        ,"text/jscript"
        ,"text/livescript"
        ,"text/x-ecmascript"
        ,"text/x-javascript"
        )
      );

  private boolean nosniff=true;
  private boolean logNosniffMismatches;
  private Integer hstsMaxAge;
  private boolean hstsIncludeSubDomains;
  private String hstsValue;

  public boolean isNosniff()
  { return nosniff;
  }

  /**
   * Send X-Content-Type-Options: nosniff. Default true.
   */
  public void setNosniff(boolean nosniff)
  { this.nosniff=nosniff;
  }

  public boolean isLogNosniffMismatches()
  { return logNosniffMismatches;
  }

  /**
   * Log the responses nosniff would make the browser refuse. Default false.
   */
  public void setLogNosniffMismatches(boolean logNosniffMismatches)
  { this.logNosniffMismatches=logNosniffMismatches;
  }

  public Integer getHstsMaxAge()
  { return hstsMaxAge;
  }

  /**
   * Send Strict-Transport-Security with this max-age, in seconds, on
   *   secure responses. Default unset: no header.
   */
  public void setHstsMaxAge(Integer hstsMaxAge)
  {
    this.hstsMaxAge=hstsMaxAge;
    buildHstsValue();
  }

  public boolean isHstsIncludeSubDomains()
  { return hstsIncludeSubDomains;
  }

  /**
   * Add includeSubDomains to Strict-Transport-Security. Default false.
   */
  public void setHstsIncludeSubDomains(boolean hstsIncludeSubDomains)
  {
    this.hstsIncludeSubDomains=hstsIncludeSubDomains;
    buildHstsValue();
  }

  /** The header value, built when configured, not per response */
  private void buildHstsValue()
  {
    hstsValue
      =hstsMaxAge==null
      ?null
      :"max-age="+hstsMaxAge+(hstsIncludeSubDomains?"; includeSubDomains":"")
      ;
  }

  @Override
  public void modify(HttpServletRequest request,HttpServletResponse response)
  {
    if (nosniff && !response.containsHeader(HDR_CONTENT_TYPE_OPTIONS))
    { response.setHeader(HDR_CONTENT_TYPE_OPTIONS,"nosniff");
    }
    // Never over plain HTTP (RFC 6797 7.2)
    if (hstsValue!=null
        && request.isSecure()
        && !response.containsHeader(HDR_STRICT_TRANSPORT_SECURITY)
       )
    { response.setHeader(HDR_STRICT_TRANSPORT_SECURITY,hstsValue);
    }
    if (logNosniffMismatches)
    { logNosniffMismatch(request,response);
    }
  }

  private void logNosniffMismatch
    (HttpServletRequest request,HttpServletResponse response)
  {
    String dest=request.getHeader(HDR_SEC_FETCH_DEST);
    if (dest==null)
    { return;
    }
    dest=dest.trim().toLowerCase(Locale.ROOT);
    boolean script=SCRIPT_DESTINATIONS.contains(dest);
    if (!script && !STYLE_DESTINATION.equals(dest))
    { return;
    }

    if (response instanceof StatusResponse)
    {
      int status=((StatusResponse) response).getStatus();
      if (status<200 || status>299)
      { return;
      }
    }

    String type=essence(response.getContentType());
    boolean accepted
      =script
      ?type!=null && JAVASCRIPT_TYPES.contains(type)
      :CSS_TYPE.equals(type)
      ;
    if (!accepted)
    {
      log.warning
        ("nosniff would refuse "+dest+" "+request.getRequestURI()
        +" served as "+(type!=null?type:"no content type")
        );
    }
  }

  /**
   * The type/subtype of a content type, without parameters, lower case, or
   *   null if there is none.
   */
  private static String essence(String contentType)
  {
    if (contentType==null)
    { return null;
    }
    int semi=contentType.indexOf(';');
    String essence
      =(semi>=0?contentType.substring(0,semi):contentType)
        .trim().toLowerCase(Locale.ROOT);
    return essence.isEmpty()?null:essence;
  }
}
