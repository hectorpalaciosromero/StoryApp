package com.storya.storyapp.Fragmentos_Admin

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.google.firebase.database.*
import com.storya.storyapp.administrador.AdaptadorCategoria
import com.storya.storyapp.administrador.Agregar_Categoria
import com.storya.storyapp.administrador.Agregar_Pdf
import com.storya.storyapp.Modelos.ModeloCategoria
import com.storya.storyapp.databinding.FragmentAdminDashboardBinding
import com.storya.storyapp.R

class Fragment_admin_dashboard : Fragment() {

    private lateinit var binding: FragmentAdminDashboardBinding
    private lateinit var mContext: Context
    private lateinit var categoriaArrayList: ArrayList<ModeloCategoria>
    private lateinit var adaptadorCategoria: AdaptadorCategoria

    override fun onAttach(context: Context) {
        super.onAttach(context)
        mContext = context
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentAdminDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.BtnAgregarCategoria.setOnClickListener {
            startActivity(Intent(requireContext(), Agregar_Categoria::class.java))
        }

        ListarCategorias()

        // Filtrado de categorías
        binding.BuscarCategoria.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {}

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(
                categoria: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                try {
                    adaptadorCategoria.filter?.filter(categoria)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        })

        binding.AgregarPdf.setOnClickListener {
            startActivity(Intent(requireContext(), Agregar_Pdf::class.java))
        }
    }

    private fun ListarCategorias() {
        categoriaArrayList = ArrayList()
        val ref = FirebaseDatabase.getInstance().getReference("Categorias")
        ref.orderByChild("categoria")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    categoriaArrayList.clear()
                    for (ds in snapshot.children) {
                        val modelo = ds.getValue(ModeloCategoria::class.java)
                        if (modelo != null) categoriaArrayList.add(modelo)
                    }
                    adaptadorCategoria = AdaptadorCategoria(requireContext(), categoriaArrayList)
                    binding.categoriasRv.adapter = adaptadorCategoria
                }

                override fun onCancelled(error: DatabaseError) {

                }
            })
    }
}
