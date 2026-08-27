package com.ailenezareti.panelnext.ui
import android.os.Bundle
import android.text.InputType
import android.view.*
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.ailenezareti.panelnext.api.ApiClient
import com.ailenezareti.panelnext.databinding.FragmentZonesBinding
import com.ailenezareti.panelnext.model.*
import com.ailenezareti.panelnext.util.ChildResolver
import kotlinx.coroutines.launch
class ZonesFragment:Fragment(){
 private var _b:FragmentZonesBinding?=null;private val b get()=_b!!;private lateinit var ad:ZoneAdapter
 override fun onCreateView(i:LayoutInflater,c:ViewGroup?,s:Bundle?)=FragmentZonesBinding.inflate(i,c,false).also{_b=it}.root
 override fun onViewCreated(v:View,s:Bundle?){ad=ZoneAdapter{z->delete(z)};b.list.layoutManager=LinearLayoutManager(requireContext());b.list.adapter=ad;b.addBtn.setOnClickListener{dialog()};load()}
 private fun load(){viewLifecycleOwner.lifecycleScope.launch{val id=ChildResolver.id(requireContext());try{ad.items=ApiClient.get(requireContext()).zones(id).body()?.zones.orEmpty()}catch(_:Exception){}}}
 private fun delete(z:GeoZone){AlertDialog.Builder(requireContext()).setTitle("${z.name} silinsin?").setPositiveButton("Sil"){_,_->viewLifecycleOwner.lifecycleScope.launch{ApiClient.get(requireContext()).deleteZone(ZoneDeleteRequest(z.id,z.child_id));load()}}.setNegativeButton("Ləğv et",null).show()}
 private fun dialog(){val ctx=requireContext();val box=LinearLayout(ctx).apply{orientation=LinearLayout.VERTICAL;setPadding(40,10,40,0)};fun e(h:String,type:Int=InputType.TYPE_CLASS_TEXT)=EditText(ctx).apply{hint=h;inputType=type;box.addView(this)};val name=e("Zona adı");val lat=e("Latitude",InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL or InputType.TYPE_NUMBER_FLAG_SIGNED);val lon=e("Longitude",InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL or InputType.TYPE_NUMBER_FLAG_SIGNED);val radius=e("Radius (m)",InputType.TYPE_CLASS_NUMBER);AlertDialog.Builder(ctx).setTitle("Yeni zona").setView(box).setPositiveButton("Yadda saxla"){_,_->val la=lat.text.toString().toDoubleOrNull();val lo=lon.text.toString().toDoubleOrNull();val r=radius.text.toString().toIntOrNull();if(name.text.isNotBlank()&&la!=null&&lo!=null&&r!=null)viewLifecycleOwner.lifecycleScope.launch{val id=ChildResolver.id(ctx);ApiClient.get(ctx).createZone(ZoneSaveRequest(child_id=id,name=name.text.toString(),latitude=la,longitude=lo,radius_m=r,notify_enter=true,notify_exit=true));load()}}.setNegativeButton("Ləğv et",null).show()}
 override fun onDestroyView(){super.onDestroyView();_b=null}
}
