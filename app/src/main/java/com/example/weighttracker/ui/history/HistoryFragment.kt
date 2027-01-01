package com.example.weighttracker.ui.history

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.weighttracker.App
import com.example.weighttracker.data.Entry
import com.example.weighttracker.databinding.FragmentHistoryBinding
import com.example.weighttracker.ui.EntryEditActivity
import com.example.weighttracker.ui.PhotoViewActivity
import com.example.weighttracker.util.PhotoStore
import kotlinx.coroutines.launch

class HistoryFragment : Fragment() {

    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val app = requireActivity().application as App
        binding.recycler.layoutManager = LinearLayoutManager(requireContext())

        app.repository.getAll().observe(viewLifecycleOwner) { list ->
            val settings = app.settingsStore.load()
            if (list.isEmpty()) {
                binding.empty.visibility = View.VISIBLE
                binding.recycler.visibility = View.GONE
            } else {
                binding.empty.visibility = View.GONE
                binding.recycler.visibility = View.VISIBLE
                binding.recycler.adapter = EntryAdapter(
                    context = requireContext(),
                    entries = list,
                    settings = settings,
                    onEdit = { EntryEditActivity.start(requireContext(), it.date) },
                    onDelete = { confirmDelete(app, it) },
                    onPhoto = { e ->
                        e.photoPath?.let {
                            startActivity(
                                PhotoViewActivity.createIntent(requireContext(), e.date, it)
                            )
                        }
                    }
                )
            }
        }
    }

    private fun confirmDelete(app: App, entry: Entry) {
        AlertDialog.Builder(requireContext())
            .setTitle("删除记录")
            .setMessage("确定删除 ${entry.date} 的记录吗？照片也会一并删除。")
            .setPositiveButton("删除") { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    app.repository.delete(entry)
                    PhotoStore.delete(requireContext(), entry.photoPath)
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
