package spiralcraft.servlet.autofilter;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;

import spiralcraft.lang.BindException;
import spiralcraft.lang.Binding;
import spiralcraft.lang.Focus;
import spiralcraft.lang.spi.SimpleChannel;
import spiralcraft.servlet.autofilter.spi.FocusFilter;

/**
 * <p>Runs expressions around the rest of the filter chain: pre before it,
 *   guard to decide whether it runs, post after it.
 * </p>
 *
 * <p>An optional configX is evaluated once, when the filter binds, and its
 *   value is held for the life of the filter. onBind is then evaluated once
 *   with that value as its subject, and pre, guard and post are bound with
 *   it as their subject, reading its fields as they are on each request.
 *   A configX struct names itself with an alias, [#alias]{ ... }.
 * </p>
 *
 * <p>The filter binds on the first request it receives, once, under a lock.
 * </p>
 */
public class ExpressionFilter
  extends AutoFilter
{
  { 
    setGlobal(true);
    setPattern("*");
  }
  
  private volatile boolean bound;
  private Binding<?> configX;
  private Binding<?> onBind;
  private Binding<?> pre;
  private Binding<?> post;
  private Binding<Boolean> guard;
  
  private void bind(HttpServletRequest request) 
    throws BindException
  { 
    Focus<?> focus=FocusFilter.getFocusChain(request);
    if (configX!=null)
    {
      configX.bind(focus);
      focus=chainConfig(focus,configX);
    }
    if (onBind!=null)
    {
      onBind.bind(focus);
      onBind.get();
    }
    if (pre!=null)
    { pre.bind(focus);
    }
    if (guard!=null)
    { guard.bind(focus);
    }
    if (post!=null)
    { post.bind(focus);
    }
  }

  /**
   * Hold the value of the bound config expression in a constant channel,
   *   chained onto the focus. The value is constant, its fields are not.
   */
  private <T> Focus<T> chainConfig(Focus<?> focus,Binding<T> config)
  {
    return focus.chain
      (new SimpleChannel<T>(config.getReflector(),config.get(),true));
  }

  /**
   * An expression evaluated once, when the filter binds, whose value is
   *   held as the subject of onBind, pre, guard and post.
   */
  public void setConfigX(Binding<?> x)
  { this.configX=x;
  }

  /**
   * An expression evaluated once, when the filter binds, with the value of
   *   configX as its subject.
   */
  public void setOnBind(Binding<?> x)
  { this.onBind=x;
  }

  public void setPre(Binding<?> x)
  { this.pre=x;
  }

  public void setGuard(Binding<Boolean> x)
  { this.guard=x;
  }
  
  public void setPost(Binding<?> x)
  { this.post=x;
  }

  @Override
  public void doFilter(
    ServletRequest request,
    ServletResponse response,
    FilterChain chain)
    throws IOException,
    ServletException
  {
    if (!bound)
    { 
      synchronized (this)
      {
        if (!bound)
        {
          try
          {
            bind((HttpServletRequest) request);
            bound=true;
          }
          catch (BindException x)
          {
            throw new ServletException
              ("Error binding expression "+getDeclarationInfo(),x);
          }
        }
      }
    }
    if (pre!=null)
    { pre.get();
    }
    if (guard==null || Boolean.TRUE.equals(guard.get()))
    { chain.doFilter(request, response);
    }
    if (post!=null)
    { post.get();
    }
    
  }

}
