const BASE='http://localhost:8080/api';
export async function api(path,options={}){const token=localStorage.getItem('ss_token');const res=await fetch(BASE+path,{...options,headers:{'Content-Type':'application/json',...(token?{Authorization:`Bearer ${token}`}:{ }),...(options.headers||{})}});const text=await res.text();let data=null;try{data=text?JSON.parse(text):null}catch{data=text}if(!res.ok)throw new Error(data?.message||data?.error||`Request failed (${res.status})`);return data;}
export const post=(path,body)=>api(path,{method:'POST',body:JSON.stringify(body)});
export const put=(path,body={})=>api(path,{method:'PUT',body:JSON.stringify(body)});
