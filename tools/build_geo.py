import json,sys,math
from shapely.geometry import shape,box,mapping
from shapely.ops import unary_union
import networkx as nx
B=box(-50.4,-25.3,-43.8,-19.6)
def load(f): return json.load(open(f))['features']
def rnd(g,n=4):
    def r(c):
        if isinstance(c[0],(int,float)): return [round(c[0],n),round(c[1],n)]
        return [r(x) for x in c]
    m=mapping(g); return {'type':m['type'],'coordinates':r(json.loads(json.dumps(m['coordinates'])))}
out={}
st=[]
for f in load('ne_10m_admin_1_states_provinces.geojson'):
    if f['properties'].get('adm0_a3')!='BRA':continue
    g=shape(f['geometry'])
    if not g.intersects(B):continue
    g=g.intersection(B).simplify(0.004)
    st.append({'type':'Feature','properties':{'uf':f['properties'].get('postal')},'geometry':rnd(g)})
out['estados']={'type':'FeatureCollection','features':st}
ua=[]
for f in load('ne_10m_urban_areas.geojson'):
    g=shape(f['geometry'])
    if g.intersects(B): ua.append({'type':'Feature','properties':{},'geometry':rnd(g.intersection(B).simplify(0.002))})
out['urbano']={'type':'FeatureCollection','features':ua}
rd=[];G=nx.Graph()
for f in load('roads.geojson'):
    g=shape(f['geometry'])
    if not g.intersects(B):continue
    g=g.intersection(B)
    p=f['properties']
    lines=[g] if g.geom_type=='LineString' else list(getattr(g,'geoms',[]))
    for l in lines:
        if l.geom_type!='LineString':continue
        cs=[(round(x,5),round(y,5)) for x,y in l.coords]
        for a,b in zip(cs,cs[1:]):
            d=math.hypot((a[0]-b[0])*math.cos(math.radians(23)),a[1]-b[1])*111
            G.add_edge(a,b,w=d)
    rd.append({'type':'Feature','properties':{'n':p.get('name') or '','t':p.get('type'),'r':p.get('scalerank')},'geometry':rnd(g.simplify(0.0015))})
out['rodovias']={'type':'FeatureCollection','features':rd}
# connect near endpoints (gaps) within 1.5 km
comp=max(nx.connected_components(G),key=len);print('nodes',G.number_of_nodes(),'main comp',len(comp),file=sys.stderr)
nodes=list(G.nodes)
import itertools
deg1=[n for n in nodes if G.degree(n)==1]
for i,a in enumerate(nodes):
    for b in nodes[i+1:]:
        if abs(a[0]-b[0])<0.08 and abs(a[1]-b[1])<0.08 and not G.has_edge(a,b):
            d=math.hypot((a[0]-b[0])*0.92,a[1]-b[1])*111
            if d<7.5: G.add_edge(a,b,w=d*1.4)
comp=max(nx.connected_components(G),key=len);print('main comp after',len(comp),file=sys.stderr)
CID={'SP':(-46.63,-23.55),'CPS':(-47.06,-22.91),'STS':(-46.33,-23.96),'SOR':(-47.46,-23.50),'SJC':(-45.88,-23.18),'RP':(-47.81,-21.18),'JUN':(-46.88,-23.19),'GRU':(-46.53,-23.46),'PIR':(-47.65,-22.73),'BAU':(-49.06,-22.31),'LIM':(-47.40,-22.56),'TAU':(-45.56,-23.03)}
cn=list(comp)
snap={k:min(cn,key=lambda n:(n[0]-v[0])**2+(n[1]-v[1])**2) for k,v in CID.items()}
for k,v in snap.items(): print(k,v,round(math.hypot(v[0]-CID[k][0],v[1]-CID[k][1])*111,1),'km',file=sys.stderr)
pairs=set()
for r in [['GRU','SP','JUN','CPS','LIM','RP'],['STS','SP','SOR'],['SP','GRU','SJC','TAU'],['CPS','PIR','BAU'],['SP','STS'],['SJC','SP','CPS'],['SP','CPS','RP'],['STS','SP','CPS'],['SP','SJC'],['PIR','LIM','CPS'],['SJC','SP','SOR'],['GRU','SP','SOR','BAU'],['SP','GRU','TAU']]:
    for a,b in zip(r,r[1:]): pairs.add((a,b))
seg={}
for a,b in pairs:
    p=nx.shortest_path(G,snap[a],snap[b],weight='w')
    km=nx.shortest_path_length(G,snap[a],snap[b],weight='w')
    pts=[list(CID[a])]+[list(x) for x in p]+[list(CID[b])]
    # thin
    from shapely.geometry import LineString
    ls=LineString(pts).simplify(0.0008)
    seg[a+'-'+b]={'km':round(km),'c':[[round(x,4),round(y,4)] for x,y in ls.coords]}
    print(a,b,round(km),'km',len(ls.coords),file=sys.stderr)
out['trechos']=seg
s=json.dumps(out,separators=(',',':'))
open('../geo.json','w').write(s);print(len(s),file=sys.stderr)
