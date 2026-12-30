package spiralcraft.servlet.rpc;

import spiralcraft.common.declare.Declarable;
import spiralcraft.common.declare.DeclarationInfo;
import spiralcraft.lang.BindException;
import spiralcraft.lang.Binding;
import spiralcraft.lang.Focus;

/**
 * Encapsulates a condition in a set of fall-through conditions that must
 *   succeed in order for an action to continue. A failed 
 * 
 * @author mike
 *
 */
public class Guard
  implements Declarable
{ 
  private DeclarationInfo declarationInfo;
  
  private Binding<Boolean> assertion;
  private Binding<Response> denialResponse;
  private Binding<?> onFailure;
  private Response defaultResponse=new Response(400,"Unable to service request");
  
  public void bind(Focus<?> focus) 
      throws BindException
  {
    if (assertion!=null)
    { assertion.bind(focus);
    }
    if (denialResponse!=null)
    { denialResponse.bind(focus);
    }
    if (onFailure!=null)
    { onFailure.bind(focus);
    }
    
  }
  
  /**
   * Check for a non-null guard response. Execute onFailure if failed. 
   * 
   * @return the response of a refusal, or null if the call may go on
   * @throws RuntimeException if the check fails with an error, which is not
   *   to let the call go on
   */
  public Response check()
  {
    try
    { 
      if (assertion!=null)
      {
        if (Boolean.TRUE.equals(assertion.get()))
        { return null;
        }
        if (onFailure!=null)
        { onFailure.get();
        }
        Response r=denialResponse!=null?denialResponse.get():null;
        return r!=null?r:defaultResponse;
      }
      else
      {
        if (denialResponse!=null)
        {
          Response r=denialResponse.get();
          if (r!=null && onFailure!=null)
          { onFailure.get();
          }
          return r;
        }
        // Always fail if nothing is configured
        return defaultResponse;
      }
      
    }
    catch (Exception x)
    { throw new RuntimeException("Error checking guard "+getDeclarationInfo(),x);
    }
  }

  /**
   * An assertion to be performed. If the assertion does not return Boolean.TRUE
   *   or has not been specified, a response will be evaluated.
   */
  public void setAssertion(Binding<Boolean> assertion)
  { this.assertion=assertion;
  }

  /**
   * An action to take when the assertion fails.
   * 
   * @param onFailure
   */
  public void setOnFailure(Binding<?> onFailure)
  { this.onFailure=onFailure;
  }

  /**
   * Determines which response to return when the assertion fails or has not been
   *   specified. If it is null, a failed assertion gets the default response,
   *   and a call without an assertion goes on.
   * 
   * @param failureResponse
   */
  public void setDenialResponse(Binding<Response> denialResponse)
  { this.denialResponse=denialResponse;
  }

  /**
   * A response to use when the assertion fails and denialResponse has not been
   *   specified
   * 
   * @param r
   */
  public void setDefaultResponse(Response r)
  { this.defaultResponse=r;
  }

  @Override
  public void setDeclarationInfo(
    DeclarationInfo declarationInfo)
  { this.declarationInfo=declarationInfo;
  }

  @Override
  public DeclarationInfo getDeclarationInfo()
  { return this.declarationInfo;
  }
}