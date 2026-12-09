package com.music.echo.offline.files;

import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.*;
import android.text.*;
import android.graphics.Typeface;
import android.view.*;
import android.widget.*;
import androidx.activity.ComponentActivity;
import androidx.documentfile.provider.DocumentFile;
import java.io.*;
import java.nio.charset.Charset;
import java.util.*;
import java.util.concurrent.*;
import java.util.regex.*;
import java.util.zip.*;

/** Seven offline tools, kept inside the existing ToxiFiles navigation and visual system. */
public final class ToxiToolsActivity extends ComponentActivity {
    public static final String EXTRA_FILE_PATH="toxifiles.tool.file_path";
    private static final int PICK_HEX=10,PICK_HASH=11,PICK_ENCODE=12,CREATE_ENCODE=13,PICK_ZIP=14,PICK_ZIP_ADD=15,PICK_TEXT=16,PICK_FOLDER_L=17,PICK_FOLDER_R=18;
    private final TaskCoordinator.Scope taskScope=new TaskCoordinator.Scope();
    private final OperationCancellation cancellation = new OperationCancellation();
    private final Handler main=new Handler(Looper.getMainLooper());
    private LinearLayout page; private Uri activeUri; private File zipCache; private EditText hexInput,hexOffsetInput,textInput; private int hexPageOffset,hexPageLength; private String textCharset="UTF-8"; private Uri textUri; private File leftDir,rightDir; private Uri leftTreeUri,rightTreeUri; private File leftSelected,rightSelected; private ListView leftList,rightList; private TextView leftPathLabel,rightPathLabel,leftTreeLabel,rightTreeLabel,status; private final Map<String,String> zipRenames=new LinkedHashMap<>(); private final Set<String> zipDeletes=new LinkedHashSet<>(); private final Map<String,File> zipAdds=new LinkedHashMap<>(); private ArrayList<String> zipOriginalNames=new ArrayList<>(); private ArrayList<String> zipVisibleOriginals=new ArrayList<>(); private ListView zipListView; private volatile byte[] hexBytes;

    @Override public void onCreate(Bundle b){setTheme(com.music.echo.offline.R.style.AppTheme);super.onCreate(b);ToxiBackNavigation.bind(this, this::handleBackNavigation);ToxiVisualSystem.initialize(this);ToxiVisualSystem.applyWindowChrome(getWindow(),false);String path=getIntent().getStringExtra(EXTRA_FILE_PATH);if(path!=null){localFile=new File(path);String ext=path.toLowerCase(Locale.ROOT);if(ext.endsWith(".zip"))showZipFile(localFile);else showTextFile(localFile);}else{int index=getIntent().getIntExtra("tool_index",-1);if(index==0)showDual();else if(index==1)showPickerTool("Professional Hex Editor","Select a file to inspect and edit binary data with byte offsets and ASCII.",PICK_HEX);else if(index==2)showCompare();else if(index==3)showPickerTool("Character Encoding Converter","Select a text file to decode and convert between supported character encodings.",PICK_ENCODE);else if(index==4)showPickerTool("Advanced ZIP Editor","Select a ZIP archive to inspect, rename, add or remove entries, and extract safely.",PICK_ZIP);else if(index==5)showPickerTool("File Integrity Studio","Select a file to calculate SHA-256, SHA-512 and CRC32 checksums.",PICK_HASH);else if(index==6)showPickerTool("Advanced Text Editor","Select a text file for encoding-aware editing, regular-expression search and syntax coloring.",PICK_TEXT);else finish();}}
    @Override protected void onResume() {
        super.onResume();
        ToxiVisualSystem.refresh(this);
        ToxiVisualSystem.applyWindowChrome(getWindow(), false);
    }

    private void showPickerTool(String title,String description,int request){shell(title,description);add(button("Choose file",()->pick(request)));}
    @Override protected void onDestroy(){cancellation.cancelActive();taskScope.close(true);if(zipCache!=null)zipCache.delete();super.onDestroy();}
    private int dp(float n){return ToxiVisualSystem.dp(ToxiThemeEngine.spacing(n));} private LinearLayout vertical(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);l.setPadding(dp(16),dp(12),dp(16),dp(20));return l;}
    private TextView label(String s,float size){return ToxiVisualSystem.text(this,s,size,ToxiVisualSystem.TEXT_PRIMARY,true);} private TextView muted(String s){return ToxiVisualSystem.text(this,s,12,ToxiVisualSystem.TEXT_SECONDARY,false);}
    private Button button(String s,Runnable r){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextSize(13);b.setTypeface(Typeface.create(ToxiVisualSystem.fontFamily(),Typeface.BOLD));b.setTextColor(ToxiVisualSystem.accentForeground());b.setGravity(Gravity.CENTER);b.setMinHeight(ToxiVisualSystem.dp(ToxiThemeEngine.touchTarget(52)));b.setPadding(dp(18),dp(12),dp(18),dp(12));b.setBackground(ToxiVisualSystem.accentSurface(16));b.setOnClickListener(v->{ToxiVisualSystem.feedback(v);r.run();});ToxiVisualSystem.interactive(b);return b;}
    private TextView styleAdapterText(View view, String value) {
        TextView row = (TextView) view;
        row.setText(value);
        row.setTextColor(ToxiVisualSystem.TEXT_PRIMARY);
        row.setTypeface(Typeface.create(ToxiVisualSystem.fontFamily(), Typeface.NORMAL));
        row.setTextSize(13);
        row.setSingleLine(true);
        row.setEllipsize(android.text.TextUtils.TruncateAt.END);
        row.setMinHeight(ToxiVisualSystem.dp(ToxiThemeEngine.touchTarget(44)));
        row.setPadding(dp(12), dp(10), dp(12), dp(10));
        row.setBackground(ToxiVisualSystem.surface(12, false));
        return row;
    }

    private ArrayAdapter<String> themedListAdapter(List<String> values) {
        return new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, values) {
            @Override public View getView(int position, View convertView, android.view.ViewGroup parent) {
                View row = super.getView(position, convertView, parent);
                return styleAdapterText(row, getItem(position));
            }
        };
    }

    private ArrayAdapter<String> themedSpinnerAdapter(String[] values) {
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, Arrays.asList(values)) {
            @Override public View getView(int position, View convertView, android.view.ViewGroup parent) {
                return styleAdapterText(super.getView(position, convertView, parent), getItem(position));
            }
            @Override public View getDropDownView(int position, View convertView, android.view.ViewGroup parent) {
                return styleAdapterText(super.getDropDownView(position, convertView, parent), getItem(position));
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        return adapter;
    }

    private EditText edit(String hint){EditText e=new EditText(this);e.setSingleLine(false);e.setTextSize(13);e.setTypeface(Typeface.MONOSPACE);e.setTextColor(ToxiVisualSystem.TEXT_PRIMARY);e.setHint(hint);e.setBackground(ToxiVisualSystem.surface(14,true));e.setPadding(dp(12),dp(10),dp(12),dp(10));return e;}
    private void shell(String title,String description){page=vertical();page.setPadding(dp(18),dp(14),dp(18),dp(34));ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setClipToPadding(false);scroll.addView(page);LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackground(ToxiVisualSystem.auroraBackground());LinearLayout header=new LinearLayout(this);header.setOrientation(LinearLayout.HORIZONTAL);header.setGravity(Gravity.CENTER_VERTICAL);header.setPadding(dp(12),dp(8),dp(16),dp(8));header.setMinimumHeight(dp(64));ImageView back=ToxiVisualSystem.iconButton(this,ToxiIcons.BACK,ToxiVisualSystem.TEXT_PRIMARY);back.setContentDescription("Back to ToxiFiles");back.setFocusable(true);back.setOnClickListener(v->handleBackNavigation());header.addView(back,new LinearLayout.LayoutParams(ToxiVisualSystem.dp(ToxiThemeEngine.touchTarget(48)),ToxiVisualSystem.dp(ToxiThemeEngine.touchTarget(48))));LinearLayout identity=new LinearLayout(this);identity.setOrientation(LinearLayout.VERTICAL);identity.setPadding(dp(10),0,0,0);TextView eyebrow=ToxiVisualSystem.text(this,"TOXIFILES  /  PRISM TOOLS",9,ToxiVisualSystem.ACCENT,true);eyebrow.setLetterSpacing(0.14f);identity.addView(eyebrow);TextView heading=label(title,21);heading.setSingleLine(true);heading.setEllipsize(android.text.TextUtils.TruncateAt.END);heading.setPadding(0,dp(3),0,0);identity.addView(heading);header.addView(identity,new LinearLayout.LayoutParams(0,-2,1f));root.addView(header);LinearLayout intro=new LinearLayout(this);intro.setOrientation(LinearLayout.VERTICAL);intro.setPadding(dp(20),dp(18),dp(20),dp(18));intro.setBackground(ToxiVisualSystem.surface(26,true));intro.setElevation(dp(2));TextView introLabel=ToxiVisualSystem.text(this,"WORKSPACE MODULE",9,ToxiVisualSystem.ACCENT,true);introLabel.setLetterSpacing(0.13f);intro.addView(introLabel);TextView descriptionView=muted(description);descriptionView.setPadding(0,dp(7),0,0);intro.addView(descriptionView);LinearLayout.LayoutParams introLp=new LinearLayout.LayoutParams(-1,-2);introLp.setMargins(dp(18),dp(6),dp(18),dp(16));root.addView(intro,introLp);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));setContentView(root);ToxiVisualSystem.revealChildren(page);}
     private void handleBackNavigation(){finish();}
     
    private void add(View v){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(8);page.addView(v,p);} private void info(String s){if(status!=null)status.setText(s);else{status=muted(s);add(status);}}
    private void pick(int req){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("*/*");i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION);startActivityForResult(i,req);}
    private String displayName(Uri u){String n=u.getLastPathSegment();try(android.database.Cursor c=ToxiUriPermissions.query(this,u,new String[]{"_display_name"})){if(c!=null&&c.moveToFirst())n=c.getString(0);}catch(Exception ignored){}return n==null?"selected file":n;}
    private byte[] readUri(Uri u,long limit)throws Exception{try(InputStream in=ToxiUriPermissions.openInputStream(this,u)){if(in==null)throw new IOException("File cannot be opened");return ToxiToolCore.readBounded(in,limit);}}
    private void writeUri(Uri u,byte[] data)throws Exception{try(OutputStream out=ToxiUriPermissions.openOutputStream(this,u,"wt")){if(out==null)throw new IOException("Destination is not writable");out.write(data);out.flush();}}
    private void runWorker(String working,Callable<String> task){info(working);taskScope.execute(TaskCoordinator.Lane.SERIAL,()->{
            OperationCancellation.Token operationToken = cancellation.begin();
            try {String result;try{result=task.call();}catch(Exception e){result="Failed: "+(e.getMessage()==null?e.getClass().getSimpleName():e.getMessage());}final String s=result;main.post(()->info(s));
            } finally { cancellation.finish(operationToken); }
        });}

    // Dual pane explorer: each pane is a real directory listing; operations are bounded and collision-safe.
    private void showDual(){shell("Dual-Pane Explorer","Select a row in either pane. Directories navigate; files can be copied, moved or deleted.");File root=android.os.Environment.getExternalStorageDirectory();leftDir=root;rightDir=root;LinearLayout panes=new LinearLayout(this);panes.setOrientation(LinearLayout.HORIZONTAL);LinearLayout a=pane(true),b=pane(false);panes.addView(a,new LinearLayout.LayoutParams(0,dp(460),1));panes.addView(b,new LinearLayout.LayoutParams(0,dp(460),1));add(panes);add(button("Copy left → right",()->transfer(false)));add(button("Move left → right",()->transfer(true)));add(button("Delete selected",()->deleteSelected()));refreshPanes();}
    private LinearLayout pane(boolean left){LinearLayout p=new LinearLayout(this);p.setOrientation(LinearLayout.VERTICAL);p.setPadding(dp(4),dp(4),dp(4),dp(4));TextView title=label(left?"LEFT":"RIGHT",12);p.addView(title);TextView path=muted("");if(left)leftPathLabel=path;else rightPathLabel=path;p.addView(path);ListView list=new ListView(this);if(left)leftList=list;else rightList=list;p.addView(list,new LinearLayout.LayoutParams(-1,dp(390)));list.setOnItemClickListener((parent,v,pos,id)->{File d=left?leftDir:rightDir;File[] fs=sorted(d);if(fs==null||pos>=fs.length)return;File f=fs[pos];if(f.isDirectory()){if(left)leftDir=f;else rightDir=f;refreshPanes();}else{if(left)leftSelected=f;else rightSelected=f;info("Selected "+f.getName());}});list.setOnItemLongClickListener((parent,v,pos,id)->{File[] fs=sorted(left?leftDir:rightDir);if(fs!=null&&pos<fs.length){File f=fs[pos];ToxiVisualSystem.dialogBuilder(this).setTitle(f.getName()).setItems(new String[]{"Open folder","Select file"},(d,w)->{if(f.isDirectory()){if(left)leftDir=f;else rightDir=f;refreshPanes();}else if(left)leftSelected=f;else rightSelected=f;}).show();}return true;});return p;}
    private File[] sorted(File d){File[] fs=d==null?null:d.listFiles();if(fs!=null)Arrays.sort(fs,(x,y)->{if(x.isDirectory()!=y.isDirectory())return x.isDirectory()?-1:1;return x.getName().compareToIgnoreCase(y.getName());});return fs;}
    private void refreshPanes(){if(leftPathLabel!=null)leftPathLabel.setText(leftDir.getAbsolutePath());if(rightPathLabel!=null)rightPathLabel.setText(rightDir.getAbsolutePath());refreshPane(leftList,leftDir,true);refreshPane(rightList,rightDir,false);}
    private void refreshPane(ListView list,File dir,boolean left){if(list==null)return;File[] fs=sorted(dir);ArrayList<String> names=new ArrayList<>();if(fs!=null){names.add("..   [parent]");for(File f:fs)names.add((f.isDirectory()?"▸  ":"   ")+f.getName());}list.setAdapter(themedListAdapter(names));list.setOnItemClickListener((p,v,pos,id)->{if(pos==0){File par=dir.getParentFile();if(par!=null){if(left)leftDir=par;else rightDir=par;refreshPanes();}return;}File[] entries=sorted(dir);if(entries==null||pos-1>=entries.length)return;File f=entries[pos-1];if(f.isDirectory()){if(left){leftDir=f;leftSelected=null;}else{rightDir=f;rightSelected=null;}refreshPanes();}else{if(left)leftSelected=f;else rightSelected=f;info("Selected: "+f.getName());}});}
    private void transfer(boolean move){File src=leftSelected;if(src==null){info("Select a file or folder in the left pane first");return;}if(rightDir==null||!rightDir.isDirectory()){info("Right pane folder is unavailable");return;}taskScope.execute(TaskCoordinator.Lane.SERIAL,()->{
            OperationCancellation.Token operationToken = cancellation.begin();
            try {String msg;try{String srcPath=src.getCanonicalPath(),dstPath=rightDir.getCanonicalPath();if(dstPath.equals(srcPath)||dstPath.startsWith(srcPath+File.separator))throw new IOException("A folder cannot be copied into itself");File dest=new File(rightDir,src.getName());if(dest.exists())throw new IOException("Destination already exists: "+dest.getName());File tmp=new File(rightDir,"."+src.getName()+".toxifiles-tmp");if(tmp.exists())FileOps.deleteTree(tmp);FileOps.copy(src,tmp);try{java.nio.file.Files.move(tmp.toPath(),dest.toPath());}catch(IOException moveError){FileOps.deleteTree(tmp);throw new IOException("Could not finalize destination item without replacing existing data",moveError);}if(move&&!FileOps.deleteTree(src))throw new IOException("Copied, but original could not be deleted");msg=(move?"Moved ":"Copied ")+src.getName();}catch(Exception e){msg="Failed: "+e.getMessage();}String result=msg;main.post(()->{info(result);if(move)leftSelected=null;refreshPanes();});
            } finally { cancellation.finish(operationToken); }
        });}
    private void deleteSelected(){File f=leftSelected!=null?leftSelected:rightSelected;if(f==null){info("Select a file first");return;}ToxiVisualSystem.dialogBuilder(this).setTitle("Delete "+f.getName()+"?").setMessage("This permanently deletes the selected file.").setNegativeButton("Cancel",null).setPositiveButton("Delete",(d,w)->taskScope.execute(TaskCoordinator.Lane.SERIAL,()->{
            OperationCancellation.Token operationToken = cancellation.begin();
            try {boolean ok=FileOps.deleteTree(f);main.post(()->{info(ok?"Deleted "+f.getName():"Delete failed");leftSelected=null;rightSelected=null;refreshPanes();});
            } finally { cancellation.finish(operationToken); }
        })).show();}

    // Folder comparator uses the Storage Access Framework so users can select folders safely.
    private void pickFolderTree(int request){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);startActivityForResult(i,request);}
    private void showCompare(){
        shell("Folder Comparator","Choose two folders using Android's folder picker. Files are matched by relative path and verified with SHA-256.");
        leftTreeLabel=muted(leftTreeUri==null?"No left folder selected":treeName(leftTreeUri));rightTreeLabel=muted(rightTreeUri==null?"No right folder selected":treeName(rightTreeUri));
        add(label("LEFT FOLDER",12));add(leftTreeLabel);add(button("Choose left folder",()->pickFolderTree(PICK_FOLDER_L)));
        add(label("RIGHT FOLDER",12));add(rightTreeLabel);add(button("Choose right folder",()->pickFolderTree(PICK_FOLDER_R)));
        TextView out=muted("Comparison has not run.");add(button("Compare folders",()->{
            if(leftTreeUri==null||rightTreeUri==null){info("Choose both folders before comparing");return;}
            Uri left=leftTreeUri,right=rightTreeUri;
            runWorker("Comparing folder trees…",()->{List<String> lines=compareDocumentTrees(left,right);StringBuilder result=new StringBuilder("Compared ").append(lines.size()).append(" paths\n\n");for(String line:lines)result.append(line).append('\n');String value=result.toString();main.post(()->out.setText(value));return "Comparison complete: "+lines.size()+" paths";});
        }));add(out);
    }
    private String treeName(Uri uri){try{DocumentFile d=DocumentFile.fromTreeUri(this,uri);return d==null||d.getName()==null?uri.toString():d.getName();}catch(Exception e){return uri.toString();}}
    private static final class TreeNode{final DocumentFile file;final String path;TreeNode(DocumentFile f,String p){file=f;path=p;}}
    private Map<String,DocumentFile> collectDocumentTree(DocumentFile root)throws IOException{
        if(root==null||!root.isDirectory())throw new IOException("Selected location is not a readable folder");
        Map<String,DocumentFile> found=new TreeMap<>();ArrayDeque<TreeNode> pending=new ArrayDeque<>();Set<String> visited=new HashSet<>();pending.add(new TreeNode(root,""));int count=0;
        while(!pending.isEmpty()){TreeNode node=pending.removeFirst();String key=node.file.getUri().toString();if(!visited.add(key))continue;DocumentFile[] children=node.file.listFiles();
            for(DocumentFile child:children){String name=child.getName();if(name==null||name.isEmpty()||name.equals(".")||name.equals(".."))continue;String relative=node.path.isEmpty()?name:node.path+"/"+name;found.put(relative,child);if(++count>ToxiToolCore.MAX_COMPARE_ENTRIES)throw new IOException("Folder comparison exceeds "+ToxiToolCore.MAX_COMPARE_ENTRIES+" entries");if(child.isDirectory())pending.addLast(new TreeNode(child,relative));}
        }return found;
    }
    private byte[] digestDocument(DocumentFile file)throws Exception{
        java.security.MessageDigest digest=java.security.MessageDigest.getInstance("SHA-256");try(InputStream in=ToxiUriPermissions.openInputStream(this,file.getUri())){if(in==null)throw new IOException("Cannot read "+file.getName());byte[] buffer=new byte[65536];int n;while((n=in.read(buffer))!=-1)digest.update(buffer,0,n);}return digest.digest();
    }
    private List<String> compareDocumentTrees(Uri leftUri,Uri rightUri)throws Exception{
        DocumentFile left=DocumentFile.fromTreeUri(this,leftUri),right=DocumentFile.fromTreeUri(this,rightUri);Map<String,DocumentFile>a=collectDocumentTree(left),b=collectDocumentTree(right);TreeSet<String> paths=new TreeSet<>();paths.addAll(a.keySet());paths.addAll(b.keySet());List<String> result=new ArrayList<>();
        for(String path:paths){DocumentFile x=a.get(path),y=b.get(path);if(x==null){result.add("RIGHT ONLY  "+path);continue;}if(y==null){result.add("LEFT ONLY   "+path);continue;}if(x.isDirectory()!=y.isDirectory()){result.add("TYPE DIFF   "+path);continue;}if(x.isDirectory()){result.add("IDENTICAL FOLDER "+path);continue;}long xs=x.length(),ys=y.length();if(xs!=ys){result.add("SIZE DIFF   "+path+" ("+xs+" vs "+ys+")");continue;}if(!java.util.Arrays.equals(digestDocument(x),digestDocument(y)))result.add("CONTENT DIFF "+path);else result.add("IDENTICAL   "+path);}
        return result;
    }

    // Hex editor
    private void showHex(Uri uri){
        activeUri=uri;shell("Professional Hex Editor","Paged hexadecimal editor with offsets and ASCII. Changes are applied to the in-memory byte array before saving the original document.");
        add(label(displayName(uri),14));hexOffsetInput=edit("Byte offset (decimal or 0x hex)");hexOffsetInput.setSingleLine(true);hexOffsetInput.setText("0");add(hexOffsetInput);
        add(button("Load 256-byte page",()->loadHexPage()));hexInput=edit("Offset 00000000   00 00 00 …   |ASCII|");hexInput.setMinLines(12);add(hexInput);
        add(button("Apply edits to this page",()->applyHexPage()));add(button("Save entire file",()->{try{if(hexBytes==null)throw new IOException("File has not finished loading");writeUri(uri,hexBytes);info("Saved entire file: "+hexBytes.length+" bytes");}catch(Exception e){info("Save failed: "+e.getMessage());}}));
        runWorker("Reading binary file…",()->{hexBytes=readUri(uri,ToxiToolCore.MAX_HEX_BYTES);main.post(()->loadHexPage());return "Loaded "+hexBytes.length+" bytes. Edit a page, apply it, then save the full file.";});
    }
    private void loadHexPage(){if(hexBytes==null){info("Binary file is still loading");return;}try{String value=hexOffsetInput.getText().toString().trim();int offset=value.startsWith("0x")||value.startsWith("0X")?(int)Long.parseLong(value.substring(2),16):Integer.parseInt(value);if(offset<0||offset>hexBytes.length)throw new IllegalArgumentException("Offset is outside the file");hexPageOffset=offset;hexPageLength=Math.min(256,hexBytes.length-offset);hexInput.setText(ToxiToolCore.formatHex(hexBytes,hexPageOffset,hexPageLength));info("Page loaded at offset "+hexPageOffset+" ("+hexPageLength+" bytes)");}catch(Exception e){info("Invalid offset: "+e.getMessage());}}
    private void applyHexPage(){if(hexBytes==null){info("Binary file is still loading");return;}try{byte[] replacement=ToxiToolCore.parseHex(hexInput.getText().toString());if(replacement.length>4096)throw new IllegalArgumentException("A page edit is limited to 4096 bytes");int tail=hexPageOffset+hexPageLength;if(tail>hexBytes.length)throw new IllegalArgumentException("Page range changed; reload it");byte[] updated=new byte[hexBytes.length-hexPageLength+replacement.length];System.arraycopy(hexBytes,0,updated,0,hexPageOffset);System.arraycopy(replacement,0,updated,hexPageOffset,replacement.length);System.arraycopy(hexBytes,tail,updated,hexPageOffset+replacement.length,hexBytes.length-tail);hexBytes=updated;hexPageLength=replacement.length;hexInput.setText(ToxiToolCore.formatHex(hexBytes,hexPageOffset,hexPageLength));info("Page applied in memory. Total file size: "+hexBytes.length+" bytes. Save to persist.");}catch(Exception e){info("Page edit rejected: "+e.getMessage());}}


    // Integrity studio
    private void showHash(Uri uri){shell("File Integrity Studio","SHA-256 and SHA-512 provide cryptographic fingerprints for integrity verification. CRC32 is a non-cryptographic checksum for accidental-corruption detection. Hashing stays offline.");add(label(displayName(uri),14));TextView resultView=muted("Calculating checksums…");add(resultView);runWorker("Computing SHA-256, SHA-512 and CRC32…",()->{Map<String,String> h=ToxiToolCore.hashes(ToxiUriPermissions.openInputStream(this,uri));StringBuilder s=new StringBuilder();for(Map.Entry<String,String>e:h.entrySet())s.append(e.getKey()).append("\n").append(e.getValue()).append("\n\n");String result=s.toString();main.post(()->resultView.setText(result));return "All three checksums calculated";});}

    // Encoding conversion
    private void showEncoding(Uri uri){shell("Character Encoding Converter","Strict decoding prevents silent replacement of malformed characters.");add(label(displayName(uri),14));String[] charsets={"UTF-8","UTF-16LE","UTF-16BE","ISO-8859-1","windows-1252","US-ASCII"};Spinner from=new Spinner(this),to=new Spinner(this);ArrayAdapter<String> adapter=themedSpinnerAdapter(charsets);from.setAdapter(adapter);to.setAdapter(adapter);to.setSelection(0);add(label("SOURCE ENCODING",12));add(from);add(label("TARGET ENCODING",12));add(to);add(button("Convert and save as…",()->{String a=(String)from.getSelectedItem(),b=(String)to.getSelectedItem();runWorker("Converting character encoding…",()->{byte[] input=readUri(uri,ToxiToolCore.MAX_TEXT_BYTES);String text=ToxiToolCore.decode(input,a);byte[] converted=ToxiToolCore.encode(text,b);main.post(()->createDocument("converted-"+displayName(uri),converted));return "Decoded "+input.length+" bytes as "+a+"; converted to "+b+" ("+converted.length+" bytes).";});}));}

    // ZIP editor
    private void showZip(Uri uri){shell("Advanced ZIP Editor","Edit archive entries offline. Rewriting is bounded, duplicate-safe and protected against path traversal.");activeUri=uri;zipRenames.clear();zipDeletes.clear();zipAdds.clear();runWorker("Loading ZIP archive…",()->{zipCache=File.createTempFile("toxifiles-edit-", ".zip",getCacheDir());try(InputStream in=ToxiUriPermissions.openInputStream(this,uri);OutputStream out=new FileOutputStream(zipCache)){if(in==null)throw new IOException("Archive cannot be opened");byte[]b=new byte[65536];int n;long total=0;while((n=in.read(b))!=-1){total+=n;if(total>ToxiToolCore.MAX_ZIP_TOTAL_BYTES)throw new IOException("Archive exceeds 512 MB edit limit");out.write(b,0,n);}}refreshZipList();return "Loaded archive "+displayName(uri);});add(button("Add file to archive",()->pick(PICK_ZIP_ADD)));add(button("Save archive changes",()->saveZip()));add(button("Extract archive",()->extractZip()));}
    private void refreshZipList(){try{List<ZipEntry> entries=ToxiToolCore.listZip(zipCache);zipOriginalNames.clear();zipVisibleOriginals.clear();ArrayList<String> labels=new ArrayList<>();for(ZipEntry e:entries){String n=e.getName();zipOriginalNames.add(n);if(zipDeletes.contains(n))continue;zipVisibleOriginals.add(n);String display=zipRenames.containsKey(n)?zipRenames.get(n):n;labels.add(display+(e.isDirectory()?"  [folder]":"  ["+ToxiVisualSystem.formatSize(e.getSize())+"]"));}main.post(()->{if(zipListView!=null)page.removeView(zipListView);ListView list=new ListView(this);zipListView=list;list.setAdapter(themedListAdapter(labels));add(list);list.setOnItemClickListener((p,v,pos,id)->{if(pos>=zipVisibleOriginals.size())return;String original=zipVisibleOriginals.get(pos);ToxiVisualSystem.dialogBuilder(this).setTitle(original).setItems(new String[]{"Rename entry","Delete entry"},(d,w)->{if(w==0)renameZipEntry(original);else{zipDeletes.add(original);refreshZipList();}}).show();});});}catch(Exception e){main.post(()->info("ZIP list failed: "+e.getMessage()));}}
    private void renameZipEntry(String original){EditText e=edit("New archive path");e.setText(zipRenames.getOrDefault(original,original));ToxiVisualSystem.dialogBuilder(this).setTitle("Rename ZIP entry").setView(e).setNegativeButton("Cancel",null).setPositiveButton("Rename",(d,w)->{try{zipRenames.put(original,ToxiToolCore.validateZipName(e.getText().toString()));refreshZipList();}catch(Exception x){info(x.getMessage());}}).show();}
    private void extractZip(){if(zipCache==null){info("No archive loaded");return;}runWorker("Extracting archive safely…",()->{File base=localFile!=null?localFile.getAbsoluteFile().getParentFile():getExternalFilesDir("Extracted");if(base==null)base=getCacheDir();File dest=new File(base,"Extracted-"+System.currentTimeMillis());if(!dest.mkdirs())throw new IOException("Cannot create extraction folder");String root=dest.getCanonicalPath()+File.separator;long total=0;int count=0;try(ZipFile z=new ZipFile(zipCache)){Enumeration<? extends ZipEntry> it=z.entries();while(it.hasMoreElements()){ZipEntry e=it.nextElement();if(++count>ToxiToolCore.MAX_ZIP_ENTRIES)throw new IOException("Too many archive entries");String name=ToxiToolCore.validateZipName(e.getName());File out=new File(dest,name);String canonical=out.getCanonicalPath();if(!canonical.startsWith(root))throw new IOException("Unsafe archive path blocked");if(e.isDirectory()){if(!out.mkdirs()&&!out.isDirectory())throw new IOException("Cannot create folder");continue;}if(e.getSize()>ToxiToolCore.MAX_ZIP_ENTRY_BYTES)throw new IOException("Archive entry exceeds 128 MB");File parent=out.getParentFile();if(parent!=null&&!parent.mkdirs()&&!parent.isDirectory())throw new IOException("Cannot create parent folder");try(InputStream in=z.getInputStream(e);OutputStream stream=new FileOutputStream(out)){byte[]b=new byte[65536];int n;while((n=in.read(b))!=-1){total+=n;if(total>ToxiToolCore.MAX_ZIP_TOTAL_BYTES)throw new IOException("Expanded archive exceeds 512 MB");stream.write(b,0,n);}}}}return "Extracted "+count+" entries to "+dest.getAbsolutePath();});}
    private void saveZip(){if(zipCache==null||(activeUri==null&&localFile==null)){info("No archive loaded");return;}runWorker("Rebuilding archive…",()->{ToxiToolCore.rewriteZip(zipCache,zipRenames,zipDeletes,zipAdds);if(localFile!=null)try(InputStream in=new FileInputStream(zipCache)){byte[]data=ToxiToolCore.readBounded(in,ToxiToolCore.MAX_ZIP_TOTAL_BYTES);ToxiToolCore.atomicWrite(localFile,data);}else try(InputStream in=new FileInputStream(zipCache);OutputStream out=ToxiUriPermissions.openOutputStream(this,activeUri,"wt")){if(out==null)throw new IOException("Original archive is not writable");byte[]b=new byte[65536];int n;while((n=in.read(b))!=-1)out.write(b,0,n);out.flush();}return "Archive saved. Entries: "+ToxiToolCore.listZip(zipCache).size();});}

    // Advanced editor
    private void showText(Uri uri){textUri=uri;localFile=null;shell("Advanced Text Editor","UTF-8 by default. Supports regex search, encoding-aware save, bounded large-file editing and lightweight code coloring.");add(label(displayName(uri),14));Spinner charset=new Spinner(this);String[] cs={"UTF-8","UTF-16LE","UTF-16BE","ISO-8859-1","windows-1252","US-ASCII"};charset.setAdapter(themedSpinnerAdapter(cs));add(label("FILE ENCODING",12));add(charset);add(button("Reload using selected encoding",()->reloadText(uri,(String)charset.getSelectedItem())));textInput=edit("Text content…");textInput.setMinLines(18);textInput.setGravity(Gravity.TOP|Gravity.LEFT);add(textInput);LinearLayout actions=new LinearLayout(this);actions.setOrientation(LinearLayout.HORIZONTAL);EditText query=edit("Search / regex");actions.addView(query,new LinearLayout.LayoutParams(0,dp(52),1));actions.addView(button("Find",()->findText(query.getText().toString())),new LinearLayout.LayoutParams(dp(80),dp(52)));add(actions);add(button("Save changes",()->{try{byte[] data=ToxiToolCore.encode(textInput.getText().toString(),(String)charset.getSelectedItem());writeUri(uri,data);info("Saved "+data.length+" bytes using "+charset.getSelectedItem());}catch(Exception e){info("Save failed: "+e.getMessage());}}));runWorker("Loading text…",()->{byte[] data=readUri(uri,ToxiToolCore.MAX_TEXT_BYTES);String value=ToxiToolCore.decode(data,(String)charset.getSelectedItem());main.post(()->{textInput.setText(value);applyHighlighting();});return "Loaded "+data.length+" bytes";});textInput.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int count){if(!applyingHighlight&&count>=0&&s.length()<200000)main.postDelayed(()->applyHighlighting(),250);}public void afterTextChanged(Editable e){}});}
    private void reloadLocalText(File file,String encoding){runWorker("Reloading text using "+encoding+"…",()->{if(file.length()>ToxiToolCore.MAX_TEXT_BYTES)throw new IOException("File exceeds 16 MB editor limit");byte[]data;try(InputStream in=new FileInputStream(file)){data=ToxiToolCore.readBounded(in,ToxiToolCore.MAX_TEXT_BYTES);}String value=ToxiToolCore.decode(data,encoding);main.post(()->{textInput.setText(value);applyHighlighting();});return "Decoded using "+encoding;});}
    private void reloadText(Uri uri,String encoding){runWorker("Reloading text using "+encoding+"…",()->{String value=ToxiToolCore.decode(readUri(uri,ToxiToolCore.MAX_TEXT_BYTES),encoding);main.post(()->{textInput.setText(value);applyHighlighting();});return "Decoded using "+encoding;});}
    private void applyHighlighting(){
        if(textInput==null||textInput.length()>200000||applyingHighlight)return;
        String s=textInput.getText().toString();android.text.SpannableString span=new android.text.SpannableString(s);int accent=ToxiVisualSystem.ACCENT;
        Set<String> keywords=new HashSet<>(Arrays.asList("class","public","private","static","void","int","long","boolean","return","new","if","else","for","while","import","package","const","let","var","function","true","false","null"));
        for(int i=0;i<s.length();){int start=i;char c=s.charAt(i);int color=0;
            if(c=='/'&&i+1<s.length()&&s.charAt(i+1)=='/'||c=='#'){while(i<s.length()&&s.charAt(i)!='\n'&&s.charAt(i)!='\r')i++;color=0xff7f9b86;}
            else if(c=='\"'||c=='\''){char quote=c;i++;boolean escaped=false;while(i<s.length()){char x=s.charAt(i++);if(escaped){escaped=false;continue;}if(x=='\\'){escaped=true;continue;}if(x==quote)break;}color=0xffd6a66f;}
            else if(Character.isLetter(c)||c=='_'||c=='$'){i++;while(i<s.length()){char x=s.charAt(i);if(!Character.isLetterOrDigit(x)&&x!='_'&&x!='$')break;i++;}if(keywords.contains(s.substring(start,i)))color=accent;}
            else if(Character.isDigit(c)){i++;while(i<s.length()&&Character.isDigit(s.charAt(i)))i++;if(i+1<s.length()&&s.charAt(i)=='.'&&Character.isDigit(s.charAt(i+1))){i++;while(i<s.length()&&Character.isDigit(s.charAt(i)))i++;}color=0xff8bb8e8;}
            else i++;
            if(color!=0)span.setSpan(new android.text.style.ForegroundColorSpan(color),start,i,android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        int sel=Math.min(textInput.getSelectionStart(),span.length());applyingHighlight=true;textInput.setText(span);textInput.setSelection(Math.max(0,sel));applyingHighlight=false;
    }
    private void findText(String q){
        if(textInput==null||q==null||q.isEmpty()){info("Enter a search expression");return;}
        if(textInput.length()>50000){info("Regex search is limited to 50,000 characters for responsiveness.");return;}
        try{DeveloperStudioCore.validateRegexPattern(q);Matcher m=Pattern.compile(q,Pattern.MULTILINE).matcher(textInput.getText());int start=textInput.getSelectionEnd();if(!m.find(start)&&!m.find(0)){info("No match");return;}textInput.requestFocus();textInput.setSelection(m.start(),m.end());info("Match at character "+m.start());}
        catch(IllegalArgumentException e){info("Regex rejected: "+e.getMessage());}
    }

    private void showZipFile(File file){shell("Advanced ZIP Editor","Edit archive entries offline. Rewriting is bounded, duplicate-safe and protected against path traversal.");localFile=file;activeUri=null;zipRenames.clear();zipDeletes.clear();zipAdds.clear();try{zipCache=File.createTempFile("toxifiles-edit-", ".zip",getCacheDir());try(InputStream in=new FileInputStream(file);OutputStream out=new FileOutputStream(zipCache)){byte[]b=new byte[65536];int n;long total=0;while((n=in.read(b))!=-1){total+=n;if(total>ToxiToolCore.MAX_ZIP_TOTAL_BYTES)throw new IOException("Archive exceeds 512 MB edit limit");out.write(b,0,n);}}refreshZipList();}catch(Exception e){info("ZIP load failed: "+e.getMessage());}add(button("Add file to archive",()->pick(PICK_ZIP_ADD)));add(button("Save archive changes",()->saveZip()));add(button("Extract archive",()->extractZip()));}
    private void showTextFile(File file){localFile=file;shell("Advanced Text Editor","UTF-8 by default. Supports regex search, encoding-aware save, bounded large-file editing and lightweight syntax highlighting.");add(label(file.getName(),14));Spinner charset=new Spinner(this);String[] cs={"UTF-8","UTF-16LE","UTF-16BE","ISO-8859-1","windows-1252","US-ASCII"};charset.setAdapter(themedSpinnerAdapter(cs));add(label("FILE ENCODING",12));add(charset);add(button("Reload using selected encoding",()->reloadLocalText(file,(String)charset.getSelectedItem())));textInput=edit("Text content…");textInput.setMinLines(18);textInput.setGravity(Gravity.TOP|Gravity.LEFT);add(textInput);EditText query=edit("Search / regex");add(query);add(button("Find regex",()->findText(query.getText().toString())));add(button("Save changes",()->{try{byte[]data=ToxiToolCore.encode(textInput.getText().toString(),(String)charset.getSelectedItem());ToxiToolCore.atomicWrite(file,data);info("Saved "+data.length+" bytes using "+charset.getSelectedItem());}catch(Exception e){info("Save failed: "+e.getMessage());}}));runWorker("Loading text…",()->{if(file.length()>ToxiToolCore.MAX_TEXT_BYTES)throw new IOException("File exceeds 16 MB editor limit");byte[]data;try(InputStream in=new FileInputStream(file)){data=ToxiToolCore.readBounded(in,ToxiToolCore.MAX_TEXT_BYTES);}String value=ToxiToolCore.decode(data,"UTF-8");main.post(()->{textInput.setText(value);applyHighlighting();});return "Loaded "+data.length+" bytes";});textInput.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int count){if(!applyingHighlight&&s.length()<200000)main.postDelayed(()->applyHighlighting(),250);}public void afterTextChanged(Editable e){}});}
    private void createDocument(String name,byte[] bytes){Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("application/octet-stream");i.putExtra(Intent.EXTRA_TITLE,name);pendingOutput=bytes;startActivityForResult(i,CREATE_ENCODE);}
    private byte[] pendingOutput; private File localFile; private boolean applyingHighlight;
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);if(result!=RESULT_OK||data==null)return;Uri uri=data.getData();
        if(uri!=null&&!ToxiUriPermissions.isSafUri(this,uri)){info("Unsupported document provider URI");return;}
        if(request==PICK_FOLDER_L||request==PICK_FOLDER_R){if(uri==null)return;try{ToxiUriPermissions.takeGranted(getContentResolver(),uri,data.getFlags());}catch(Exception ignored){}if(request==PICK_FOLDER_L){leftTreeUri=uri;if(leftTreeLabel!=null)leftTreeLabel.setText(treeName(uri));}else{rightTreeUri=uri;if(rightTreeLabel!=null)rightTreeLabel.setText(treeName(uri));}info("Folder selected: "+treeName(uri));return;}
        if(uri==null)return;try{ToxiUriPermissions.takeGranted(getContentResolver(),uri,data.getFlags());}catch(Exception ignored){}
        switch(request){case PICK_HEX:showHex(uri);break;case PICK_HASH:showHash(uri);break;case PICK_ENCODE:showEncoding(uri);break;case CREATE_ENCODE:try{writeUri(uri,pendingOutput);info("Converted file saved: "+displayName(uri));}catch(Exception e){info("Save failed: "+e.getMessage());}pendingOutput=null;break;case PICK_ZIP:showZip(uri);break;case PICK_ZIP_ADD:try{File f=File.createTempFile("toxifiles-add-", ".bin",getCacheDir());try(InputStream in=ToxiUriPermissions.openInputStream(this,uri);OutputStream out=new FileOutputStream(f)){if(in==null)throw new IOException("Cannot read selected file");byte[]b=new byte[65536];int n;long total=0;while((n=in.read(b))!=-1){total+=n;if(total>ToxiToolCore.MAX_ZIP_ENTRY_BYTES)throw new IOException("Added file exceeds 128 MB");out.write(b,0,n);}}zipAdds.put(displayName(uri),f);info("Queued "+displayName(uri)+" for archive");}catch(Exception e){info("Add failed: "+e.getMessage());}break;case PICK_TEXT:showText(uri);break;}
    }

}
